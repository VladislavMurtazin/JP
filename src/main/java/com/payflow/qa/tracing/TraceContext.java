package com.payflow.qa.tracing;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import java.util.Optional;
import org.slf4j.MDC;

/** OpenTelemetry trace context with Jaeger-compatible trace ID in SLF4J MDC. */
public final class TraceContext {

  public static final String TRACE_ID_KEY = "traceId";
  public static final String SPAN_ID_KEY = "spanId";

  private static final Tracer TRACER =
      GlobalOpenTelemetry.getTracer("com.payflow.qa");

  private static final ThreadLocal<Span> CURRENT = new ThreadLocal<>();
  private static final ThreadLocal<Scope> SCOPE = new ThreadLocal<>();

  private TraceContext() {}

  public static Span startTestSpan(String testName) {
    Span span =
        TRACER.spanBuilder(testName).setSpanKind(SpanKind.CLIENT).startSpan();
    CURRENT.set(span);
    SCOPE.set(span.makeCurrent());
    String traceId = span.getSpanContext().getTraceId();
    String spanId = span.getSpanContext().getSpanId();
    MDC.put(TRACE_ID_KEY, traceId);
    MDC.put(SPAN_ID_KEY, spanId);
    return span;
  }

  public static void endCurrentSpan(boolean failed) {
    Span span = CURRENT.get();
    if (span != null) {
      if (failed) {
        span.setStatus(StatusCode.ERROR);
      } else {
        span.setStatus(StatusCode.OK);
      }
      span.end();
    }
    Scope scope = SCOPE.get();
    if (scope != null) {
      scope.close();
    }
    CURRENT.remove();
    SCOPE.remove();
    MDC.remove(TRACE_ID_KEY);
    MDC.remove(SPAN_ID_KEY);
  }

  public static Optional<String> currentTraceId() {
    return Optional.ofNullable(MDC.get(TRACE_ID_KEY));
  }

  public static Tracer tracer() {
    return TRACER;
  }
}
