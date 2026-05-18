package com.payflow.qa.security;

import com.payflow.qa.config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lightweight OWASP ZAP API wrapper for headless baseline scans in CI.
 * Requires ZAP daemon (see docker-compose).
 */
public class ZapScanClient {

  private static final Logger LOG = LoggerFactory.getLogger(ZapScanClient.class);

  private final String baseUrl;
  private final HttpClient httpClient;

  public ZapScanClient() {
    AppConfig config = AppConfig.getInstance();
    this.baseUrl =
        "http://" + config.getZapHost() + ":" + config.getZapPort();
    this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  }

  public boolean isAvailable() {
    try {
      HttpRequest request =
          HttpRequest.newBuilder(URI.create(baseUrl + "/JSON/core/view/version/")).GET().build();
      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      return response.statusCode() == 200;
    } catch (Exception e) {
      LOG.debug("ZAP not available: {}", e.getMessage());
      return false;
    }
  }

  public void spiderUrl(String targetUrl) throws Exception {
    LOG.info("Starting ZAP spider for {}", targetUrl);
    String encoded = java.net.URLEncoder.encode(targetUrl, java.nio.charset.StandardCharsets.UTF_8);
    HttpRequest request =
        HttpRequest.newBuilder(
                URI.create(baseUrl + "/JSON/spider/action/scan/?url=" + encoded))
            .GET()
            .build();
    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  public boolean isSpiderComplete() {
    try {
      HttpRequest request =
          HttpRequest.newBuilder(URI.create(baseUrl + "/JSON/spider/view/status/")).GET().build();
      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      return response.body() != null && response.body().contains("\"status\":\"100\"");
    } catch (Exception e) {
      LOG.debug("Spider status check failed: {}", e.getMessage());
      return false;
    }
  }

  public void downloadHtmlReport(Path target) throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create(baseUrl + "/OTHER/core/other/htmlreport/")).GET().build();
    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    Files.writeString(target, response.body() != null ? response.body() : "<html><body>empty</body></html>");
  }
}
