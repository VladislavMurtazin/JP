package com.payflow.qa.tracing;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Allure @Step equivalent with nested OTel span (Jaeger correlation). */
public final class TracedStep {

  private static final Logger LOG = LoggerFactory.getLogger(TracedStep.class);

  private TracedStep() {}

  public static <T> T step(String name, Supplier<T> action) {
    String uuid = UUID.randomUUID().toString();
    StepResult result = new StepResult().setName(name);
    Allure.getLifecycle().startStep(uuid, result);

    Span span = TraceContext.tracer().spanBuilder(name).startSpan();
    try (Scope scope = span.makeCurrent()) {
      LOG.info("STEP: {}", name);
      T value = action.get();
      Allure.getLifecycle().updateStep(uuid, step -> step.setStatus(Status.PASSED));
      span.setStatus(StatusCode.OK);
      return value;
    } catch (Throwable t) {
      Allure.getLifecycle().updateStep(uuid, step -> step.setStatus(Status.FAILED));
      span.setStatus(StatusCode.ERROR).recordException(t);
      throw t;
    } finally {
      Allure.getLifecycle().stopStep(uuid);
      span.end();
    }
  }

  public static void step(String name, Runnable action) {
    step(
        name,
        () -> {
          action.run();
          return null;
        });
  }
}
