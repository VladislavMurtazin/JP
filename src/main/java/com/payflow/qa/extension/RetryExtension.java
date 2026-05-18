package com.payflow.qa.extension;

import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RetryExtension implements InvocationInterceptor {

  private static final Logger LOG = LoggerFactory.getLogger(RetryExtension.class);

  @Override
  public void interceptTestMethod(
      Invocation<Void> invocation,
      ReflectiveInvocationContext<Method> context,
      ExtensionContext extensionContext)
      throws Throwable {
    Retry retry = extensionContext.getRequiredTestMethod().getAnnotation(Retry.class);
    if (retry == null) {
      invocation.proceed();
      return;
    }

    int attempts = 0;
    Throwable lastError = null;
    while (attempts < retry.maxAttempts()) {
      try {
        invocation.proceed();
        if (attempts > 0) {
          LOG.info("Test passed on attempt {}", attempts + 1);
        }
        return;
      } catch (Throwable t) {
        lastError = t;
        attempts++;
        if (attempts < retry.maxAttempts()) {
          long delay = retry.backoffMs() * (1L << (attempts - 1));
          LOG.warn(
              "Test failed (attempt {}/{}), retrying in {}ms: {}",
              attempts,
              retry.maxAttempts(),
              delay,
              t.getMessage());
          Thread.sleep(delay);
        }
      }
    }
    throw lastError;
  }
}
