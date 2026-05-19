package com.payflow.qa.support;

import static com.github.tomakehurst.wiremock.client.WireMock.absent;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.payflow.qa.config.AppConfig;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** In-process mock of PayFlow API + static UI for local/CI runs without real SUT. */
public final class WireMockSupport {

  private static final Logger LOG = LoggerFactory.getLogger(WireMockSupport.class);
  private static final AtomicInteger SUBSCRIPTION_COUNTER = new AtomicInteger(1000);

  private static WireMockServer server;

  private WireMockSupport() {}

  public static synchronized WireMockServer start() {
    if (server != null && server.isRunning()) {
      return server;
    }
    server = new WireMockServer(wireMockConfig().dynamicPort());
    server.start();
    stubApi();
    stubUi();
    String baseUrl = "http://localhost:" + server.port();
    AppConfig config = AppConfig.getInstance();
    config.setApiBaseUrl(baseUrl);
    config.setUiBaseUrl(baseUrl + "/ui/recurring-form.html");
    LOG.info("WireMock started at {}", baseUrl);
    return server;
  }

  public static synchronized void stop() {
    if (server != null) {
      server.stop();
      server = null;
      AppConfig.reset();
    }
  }

  public static int port() {
    return start().port();
  }

  private static void stubApi() {
    server.stubFor(
        post(urlEqualTo("/api/v1/subscriptions"))
            .withHeader("Authorization", matching("Bearer .*"))
            .willReturn(
                aResponse()
                    .withStatus(201)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        """
                        {"id":"sub_%s","status":"ACTIVE"}
                        """
                            .formatted(UUID.randomUUID()))));

    server.stubFor(
        get(urlPathMatching("/api/v1/subscriptions/.*"))
            .withHeader("Authorization", matching("Bearer .*"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        """
                        {"id":"sub_1","userId":"user_a","merchantId":"MERCHANT_123","amount":99.99,"status":"ACTIVE"}
                        """)));

    server.stubFor(
        put(urlPathMatching("/api/v1/subscriptions/.*"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"id\":\"sub_1\",\"status\":\"PAUSED\"}")));

    server.stubFor(
        delete(urlPathMatching("/api/v1/subscriptions/.*"))
            .willReturn(aResponse().withStatus(204)));

    server.stubFor(
        get(urlEqualTo("/api/v1/subscriptions"))
            .withHeader("Authorization", matching("Bearer .*"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(buildSubscriptionList(120))));

    server.stubFor(
        get(urlEqualTo("/api/v1/subscriptions"))
            .atPriority(10)
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withHeader("Access-Control-Allow-Origin", "*")
                    .withBody(buildSubscriptionList(120))));

    // IDOR: user_b cannot access user_a subscription
    server.stubFor(
        get(urlEqualTo("/api/v1/subscriptions/sub_foreign"))
            .withHeader("Authorization", matching("Bearer .*"))
            .willReturn(
                aResponse()
                    .withStatus(403)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"error\":\"FORBIDDEN\"}")));

    server.stubFor(
        post(urlEqualTo("/api/v1/subscriptions"))
            .withRequestBody(matching(".*\"amount\"\\s*:\\s*-.*"))
            .atPriority(1)
            .willReturn(
                aResponse()
                    .withStatus(400)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"error\":\"INVALID_AMOUNT\"}")));

    server.stubFor(
        post(urlEqualTo("/api/v1/auth/token"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"access_token\":\"mock-token\"}")));

    server.stubFor(
        post(urlEqualTo("/api/v1/subscriptions"))
            .withHeader("Authorization", absent())
            .atPriority(1)
            .willReturn(
                aResponse()
                    .withStatus(401)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"error\":\"UNAUTHORIZED\"}")));
  }

  private static String buildSubscriptionList(int count) {
    StringBuilder items = new StringBuilder("[");
    for (int i = 0; i < count; i++) {
      if (i > 0) {
        items.append(",");
      }
      items.append(
          "{\"id\":\"sub_")
          .append(SUBSCRIPTION_COUNTER.incrementAndGet())
          .append("\",\"amount\":10.0}");
    }
    items.append("]");
    return "{\"items\":" + items + ",\"total\":" + count + "}";
  }

  private static void stubUi() {
    String html =
        """
        <!DOCTYPE html>
        <html lang="en">
        <head><meta charset="UTF-8"><title>Recurring Payment</title></head>
        <body>
          <h1 data-testid="page-title">Recurring Payment Setup</h1>
          <form id="recurring-form" data-testid="recurring-form">
            <label>Amount <input name="amount" type="number" data-testid="amount-input" /></label>
            <label>Currency <select name="currency" data-testid="currency-select">
              <option value="RUB">RUB</option><option value="USD">USD</option>
            </select></label>
            <label>Start date <input name="startDate" type="date" data-testid="start-date-input" /></label>
            <label>Day of month <input name="dayOfMonth" type="number" min="1" max="28" data-testid="day-input" /></label>
            <button type="button" data-testid="submit-btn">Create subscription</button>
          </form>
          <div data-testid="error-banner" role="alert" hidden></div>
          <ul data-testid="subscription-list"></ul>
          <script>
            const form = document.getElementById('recurring-form');
            const errorBanner = document.querySelector('[data-testid="error-banner"]');
            document.querySelector('[data-testid="submit-btn"]').addEventListener('click', () => {
              errorBanner.hidden = true;
              const amount = parseFloat(form.amount.value);
              const startDate = form.startDate.value;
              const day = parseInt(form.dayOfMonth.value, 10);
              const errors = [];
              if (!String(form.amount.value || '').trim()) errors.push('Amount is required');
              if (Number.isNaN(amount) || amount < 0) errors.push('Amount must be positive');
              if (!startDate) errors.push('Start date is required');
              if (startDate && new Date(startDate + 'T00:00:00') < new Date('2020-01-01')) errors.push('Invalid start date');
              if (!String(form.dayOfMonth.value || '').trim()) errors.push('Day is required');
              if (errors.length) {
                errorBanner.textContent = errors.join('; ');
                errorBanner.hidden = false;
                return;
              }
              document.querySelector('[data-testid="page-title"]').textContent = 'Subscription created';
            });
            fetch('/api/v1/subscriptions').then(r => r.json()).then(data => {
              const list = document.querySelector('[data-testid="subscription-list"]');
              (data.items || []).forEach(item => {
                const li = document.createElement('li');
                li.textContent = item.id;
                list.appendChild(li);
              });
            });
          </script>
        </body>
        </html>
        """;
    server.stubFor(
        get(urlPathEqualTo("/ui/recurring-form.html"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "text/html")
                    .withBody(html)));
  }
}
