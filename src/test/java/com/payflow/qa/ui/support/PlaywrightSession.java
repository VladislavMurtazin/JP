package com.payflow.qa.ui.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.payflow.qa.config.AppConfig;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Per-test Playwright session — thread-local, no static browser sharing across tests. */
public final class PlaywrightSession implements AutoCloseable {

  private static final Logger LOG = LoggerFactory.getLogger(PlaywrightSession.class);

  private final Playwright playwright;
  private final Browser browser;
  private final BrowserContext context;
  private final Page page;

  public PlaywrightSession() {
    this("chromium");
  }

  public PlaywrightSession(String browserName) {
    AppConfig config = AppConfig.getInstance();
    playwright = Playwright.create();
    BrowserType.LaunchOptions launchOptions =
        new BrowserType.LaunchOptions()
            .setHeadless(config.isHeadless())
            .setArgs(
                List.of(
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--disable-gpu"));
    browser =
        switch (browserName.toLowerCase()) {
          case "firefox" -> playwright.firefox().launch(launchOptions);
          case "webkit" -> playwright.webkit().launch(launchOptions);
          default -> playwright.chromium().launch(launchOptions);
        };
    context =
        browser.newContext(
            new Browser.NewContextOptions()
                .setViewportSize(1280, 720)
                .setRecordVideoDir(Path.of("target/videos")));
    page = context.newPage();
    page.setDefaultTimeout(config.getDefaultTimeout().toMillis());
    LOG.debug("Playwright session started: browser={}", browserName);
  }

  public Page page() {
    return page;
  }

  public BrowserContext context() {
    return context;
  }

  public void captureScreenshotOnFailure(String testName) {
    Path path = Path.of("target/screenshots", testName.replaceAll("[^a-zA-Z0-9_-]", "_") + ".png");
    path.getParent().toFile().mkdirs();
    page.screenshot(new Page.ScreenshotOptions().setPath(path).setFullPage(true));
    LOG.info("Screenshot saved: {}", path);
  }

  @Override
  public void close() {
    try {
      context.close();
    } finally {
      try {
        browser.close();
      } finally {
        playwright.close();
      }
    }
  }
}
