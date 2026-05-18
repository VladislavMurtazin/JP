package com.payflow.qa.extension;

import com.payflow.qa.logging.CorrelationIdFilter;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs test lifecycle and sets correlation ID per test (no static shared state). */
public class TestLifecycleExtension implements BeforeEachCallback, AfterEachCallback {

  private static final Logger LOG = LoggerFactory.getLogger(TestLifecycleExtension.class);

  @Override
  public void beforeEach(ExtensionContext context) {
    String correlationId = CorrelationIdFilter.start();
    LOG.info(
        "START test: {} [{}] correlationId={}",
        context.getDisplayName(),
        context.getRequiredTestClass().getSimpleName(),
        correlationId);
  }

  @Override
  public void afterEach(ExtensionContext context) {
    LOG.info(
        "END test: {} — {}",
        context.getDisplayName(),
        context.getExecutionException().map(Throwable::getMessage).orElse("PASSED"));
    CorrelationIdFilter.clear();
  }
}
