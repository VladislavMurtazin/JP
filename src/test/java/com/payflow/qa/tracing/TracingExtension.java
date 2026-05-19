package com.payflow.qa.tracing;

import io.opentelemetry.api.trace.Span;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Starts OTel span per test and puts traceId into MDC (Jaeger correlation). */
public class TracingExtension implements BeforeEachCallback, AfterEachCallback {

  private static final Logger LOG = LoggerFactory.getLogger(TracingExtension.class);

  @Override
  public void beforeEach(ExtensionContext context) {
    if (!OpenTelemetryBootstrap.isEnabled()) {
      return;
    }
    Span span = TraceContext.startTestSpan(context.getDisplayName());
    LOG.info("Trace started: traceId={}", span.getSpanContext().getTraceId());
  }

  @Override
  public void afterEach(ExtensionContext context) {
    if (!OpenTelemetryBootstrap.isEnabled()) {
      return;
    }
    boolean failed = context.getExecutionException().isPresent();
    TraceContext.endCurrentSpan(failed);
  }
}
