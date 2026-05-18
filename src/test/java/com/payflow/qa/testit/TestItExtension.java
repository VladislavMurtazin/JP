package com.payflow.qa.testit;

import com.payflow.qa.logging.CorrelationIdFilter;
import com.payflow.qa.tracing.TraceContext;
import io.qameta.allure.Allure;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Adds Allure TMS links from {@link TmsLink} and syncs results to TestIT when configured. */
public class TestItExtension implements BeforeEachCallback, AfterEachCallback {

  private static final Logger LOG = LoggerFactory.getLogger(TestItExtension.class);
  private final TestItClient client = new TestItClient();

  @Override
  public void beforeEach(ExtensionContext context) {
    findTmsLinks(context).forEach(this::addAllureTmsLink);
  }

  @Override
  public void afterEach(ExtensionContext context) {
    Optional<String> workItemId = findTmsLinks(context).findFirst();
    if (workItemId.isEmpty()) {
      return;
    }
    boolean passed = context.getExecutionException().isEmpty();
    String traceId = TraceContext.currentTraceId().orElse(CorrelationIdFilter.start());
    client.publishResult(workItemId.get(), context.getDisplayName(), passed, traceId);
  }

  private java.util.stream.Stream<String> findTmsLinks(ExtensionContext context) {
    java.util.stream.Stream<String> fromMethod =
        context
            .getTestMethod()
            .stream()
            .flatMap(method -> Arrays.stream(method.getAnnotationsByType(TmsLink.class)))
            .map(TmsLink::value);
    java.util.stream.Stream<String> fromClass =
        context
            .getTestClass()
            .stream()
            .flatMap(type -> Arrays.stream(type.getAnnotationsByType(TmsLink.class)))
            .map(TmsLink::value);
    return java.util.stream.Stream.concat(fromMethod, fromClass);
  }

  private void addAllureTmsLink(String workItemId) {
    String base = TestItConfig.baseUrl();
    String url =
        base != null && !base.isBlank()
            ? base + "/projects/" + TestItConfig.projectId() + "/tests/" + workItemId
            : workItemId;
    Allure.link(workItemId, "tms", url);
    LOG.debug("Allure TMS link: {} -> {}", workItemId, url);
  }
}
