package com.payflow.qa.api.contracts;

import static org.hamcrest.Matchers.notNullValue;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import io.restassured.RestAssured;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@Tag("contract")
@ExtendWith(PactConsumerTestExt.class)
class CreateSubscriptionPactTest {

  @Pact(consumer = "payflow-recurring-ui", provider = "payflow-subscription-api")
  V4Pact createSubscriptionPact(PactDslWithProvider builder) {
    return builder
        .given("merchant is authenticated")
        .uponReceiving("create recurring subscription")
        .path("/api/v1/subscriptions")
        .method("POST")
        .headers("Content-Type", "application/json", "Authorization", "Bearer token")
        .body(
            """
            {"userId":"user_a","merchantId":"MERCHANT_123","amount":99.99,"currency":"RUB","schedule":{"every":"MONTH","day":15}}
            """)
        .willRespondWith()
        .status(201)
        .headers(Map.of("Content-Type", "application/json"))
        .body("{\"id\":\"sub_pact_1\",\"status\":\"ACTIVE\"}")
        .toPact(V4Pact.class);
  }

  @Test
  @PactTestFor(pactMethod = "createSubscriptionPact")
  void verifyCreateSubscriptionContract(MockServer mockServer) {
    RestAssured.given()
        .baseUri(mockServer.getUrl())
        .header("Authorization", "Bearer token")
        .contentType("application/json")
        .body(
            """
            {"userId":"user_a","merchantId":"MERCHANT_123","amount":99.99,"currency":"RUB","schedule":{"every":"MONTH","day":15}}
            """)
        .when()
        .post("/api/v1/subscriptions")
        .then()
        .statusCode(201)
        .body("id", notNullValue());
  }
}
