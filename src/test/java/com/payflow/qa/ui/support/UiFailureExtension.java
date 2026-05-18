package com.payflow.qa.ui.support;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Attaches Playwright screenshot to Allure on UI test failure. */
public class UiFailureExtension implements AfterEachCallback {

  private static final Logger LOG = LoggerFactory.getLogger(UiFailureExtension.class);

  @Override
  public void afterEach(ExtensionContext context) {
    context
        .getExecutionException()
        .ifPresent(
            ex -> {
              context
                  .getStore(ExtensionContext.Namespace.GLOBAL)
                  .get(context.getUniqueId() + ".session", PlaywrightSession.class)
                  .ifPresent(
                      session -> {
                        try {
                          byte[] png = session.page().screenshot();
                          Allure.addAttachment(
                              "failure-screenshot",
                              "image/png",
                              new ByteArrayInputStream(png),
                              "png");
                          LOG.info("Failure screenshot attached for {}", context.getDisplayName());
                        } catch (Exception screenshotError) {
                          LOG.warn("Could not capture screenshot: {}", screenshotError.getMessage());
                        }
                      });
            });
  }

  public static void registerSession(ExtensionContext context, PlaywrightSession session) {
    context
        .getStore(ExtensionContext.Namespace.GLOBAL)
        .put(context.getUniqueId() + ".session", session);
  }
}
