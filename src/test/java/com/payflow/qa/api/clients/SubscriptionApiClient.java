package com.payflow.qa.api.clients;

import com.payflow.qa.config.AppConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubscriptionApiClient {

  private static final Logger LOG = LoggerFactory.getLogger(SubscriptionApiClient.class);

  private final String baseUri;
  private final RequestSpecification spec;

  public SubscriptionApiClient() {
    this(AppConfig.getInstance().getApiBaseUrl(), null);
  }

  public SubscriptionApiClient(String baseUri, String bearerToken) {
    this.baseUri = baseUri;
    this.spec =
        RestAssured.given()
            .baseUri(baseUri)
            .filter(new AllureRestAssured())
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON)
            .auth()
            .oauth2(bearerToken != null ? bearerToken : "");
  }

  public Response create(String jsonBody) {
    LOG.info("POST /api/v1/subscriptions");
    return spec.body(jsonBody).when().post("/api/v1/subscriptions");
  }

  public Response getById(String id) {
    LOG.info("GET /api/v1/subscriptions/{}", id);
    return spec.when().get("/api/v1/subscriptions/{id}", id);
  }

  public Response update(String id, String jsonBody) {
    LOG.info("PUT /api/v1/subscriptions/{}", id);
    return spec.body(jsonBody).when().put("/api/v1/subscriptions/{id}", id);
  }

  public Response delete(String id) {
    LOG.info("DELETE /api/v1/subscriptions/{}", id);
    return spec.when().delete("/api/v1/subscriptions/{id}", id);
  }

  public Response list() {
    LOG.info("GET /api/v1/subscriptions");
    return spec.when().get("/api/v1/subscriptions");
  }

  public SubscriptionApiClient withToken(String token) {
    return new SubscriptionApiClient(baseUri, token);
  }
}
