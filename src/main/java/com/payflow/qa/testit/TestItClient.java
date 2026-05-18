package com.payflow.qa.testit;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Minimal TestIT API v2 client — publishes automated test results. */
public class TestItClient {

  private static final Logger LOG = LoggerFactory.getLogger(TestItClient.class);
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

  public void publishResult(String workItemId, String testName, boolean passed, String traceId) {
    if (!TestItConfig.isEnabled()) {
      LOG.debug("TestIT sync skipped (TESTIT_PRIVATE_TOKEN not set)");
      return;
    }
    try {
      String body =
          MAPPER.writeValueAsString(
              Map.of(
                  "outcome",
                  passed ? "Passed" : "Failed",
                  "message",
                  testName,
                  "traces",
                  traceId != null ? traceId : "",
                  "date",
                  Instant.now().toString(),
                  "autotestName",
                  testName));

      HttpRequest request =
          HttpRequest.newBuilder()
              .uri(
                  URI.create(
                      TestItConfig.baseUrl()
                          + "/api/v2/workItems/"
                          + workItemId
                          + "/testResults"))
              .header("Authorization", "PrivateToken " + TestItConfig.apiToken())
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build();

      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 300) {
        LOG.warn("TestIT publish failed: HTTP {} — {}", response.statusCode(), response.body());
      } else {
        LOG.info("TestIT result published for work item {}", workItemId);
      }
    } catch (Exception e) {
      LOG.warn("TestIT publish error: {}", e.getMessage());
    }
  }
}
