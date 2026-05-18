package com.payflow.qa.api.tests;

import static org.hamcrest.Matchers.equalTo;

import com.payflow.qa.BaseTest;
import com.payflow.qa.security.JwtTokenFactory;
import com.payflow.qa.config.SutBootstrap;
import com.payflow.qa.support.WireMockSupport;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Epic("Recurring Payments")
@Feature("Security")
@Tag("security")
@Execution(ExecutionMode.CONCURRENT)
class SubscriptionSecurityTest extends BaseTest {

  @BeforeAll
  static void startSut() {
    SutBootstrap.ensureStarted();
  }

  @Test
  @Story("IDOR")
  @DisplayName("User cannot access another user's subscription")
  void userCannotAccessForeignSubscription() {
    String token = JwtTokenFactory.createToken("user_b", "MERCHANT_123");
    RestAssured.given()
        .baseUri("http://localhost:" + WireMockSupport.port())
        .header("Authorization", "Bearer " + token)
        .when()
        .get("/api/v1/subscriptions/sub_foreign")
        .then()
        .statusCode(403)
        .body("error", equalTo("FORBIDDEN"));
  }

  @Test
  @Story("Auth")
  @DisplayName("Request without JWT is rejected")
  void requestWithoutJwtIsRejected() {
    RestAssured.given()
        .baseUri("http://localhost:" + WireMockSupport.port())
        .contentType("application/json")
        .body("{\"userId\":\"user_a\",\"merchantId\":\"M1\",\"amount\":10,\"currency\":\"RUB\"}")
        .when()
        .post("/api/v1/subscriptions")
        .then()
        .statusCode(401)
        .body("error", equalTo("UNAUTHORIZED"));
  }
}
