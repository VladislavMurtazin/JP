package com.payflow.qa.config;

import com.payflow.qa.support.WireMockSupport;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Starts mock SUT (WireMock) for {@code dev} or connects to real staging/prod URLs from YAML.
 *
 * <p>Usage: {@code SutBootstrap.ensureStarted()} in {@code @BeforeAll}.
 */
public final class SutBootstrap {

  private static final Logger LOG = LoggerFactory.getLogger(SutBootstrap.class);
  private static volatile boolean initialized;

  private SutBootstrap() {}

  public static void ensureStarted() {
    if (initialized) {
      return;
    }
    synchronized (SutBootstrap.class) {
      if (initialized) {
        return;
      }
      AppConfig config = AppConfig.getInstance();
      if (config.isUseMockSut()) {
        WireMockSupport.start();
        LOG.info("Mock SUT (WireMock) active on port {}", WireMockSupport.port());
      } else {
        LOG.info(
            "Real SUT mode [{}]: api={}, ui={}",
            ProfileManager.currentEnv(),
            config.getApiBaseUrl(),
            config.getUiBaseUrl());
        assertReachable(config.getApiBaseUrl() + "/actuator/health", true);
      }
      initialized = true;
    }
  }

  public static void reset() {
    synchronized (SutBootstrap.class) {
      if (AppConfig.getInstance().isUseMockSut()) {
        WireMockSupport.stop();
      }
      AppConfig.reset();
      initialized = false;
    }
  }

  public static String apiBaseUrl() {
    ensureStarted();
    return AppConfig.getInstance().getApiBaseUrl();
  }

  private static void assertReachable(String url, boolean soft) {
    try {
      HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
      HttpRequest request =
          HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(5)).build();
      HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
      LOG.info("SUT health check {} -> HTTP {}", url, response.statusCode());
    } catch (Exception e) {
      String message = "Staging SUT not reachable at " + url + ": " + e.getMessage();
      if (soft || "true".equalsIgnoreCase(System.getenv("SUT_HEALTH_SOFT"))) {
        LOG.warn(message);
      } else {
        throw new IllegalStateException(message, e);
      }
    }
  }
}
