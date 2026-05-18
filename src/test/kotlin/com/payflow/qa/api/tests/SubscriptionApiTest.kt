package com.payflow.qa.api.tests

import com.payflow.qa.dsl.SchedulePeriod
import com.payflow.qa.dsl.createRecurringSubscription
import com.payflow.qa.dsl.createRecurringSubscriptionAndPost
import com.payflow.qa.security.JwtTokenFactory
import com.payflow.qa.config.SutBootstrap
import com.payflow.qa.support.WireMockSupport
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.restassured.RestAssured
import io.restassured.module.jsv.JsonSchemaValidator
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.lessThan
import org.hamcrest.Matchers.notNullValue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Epic("Recurring Payments")
@Feature("API")
@Tag("api")
@Execution(ExecutionMode.CONCURRENT)
class SubscriptionApiTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun startSut() {
            SutBootstrap.ensureStarted()
        }
    }

    @Test
    @DisplayName("User can create monthly subscription via Kotlin DSL")
    fun userCanCreateMonthlySubscription() {
        val token = JwtTokenFactory.createToken("user_a", "MERCHANT_123")
        createRecurringSubscriptionAndPost("http://localhost:${WireMockSupport.port()}") {
            user = "user_a"
            merchant = "MERCHANT_123"
            amount = 99.99
            currency = "RUB"
            this.token = token
            schedule {
                every = SchedulePeriod.MONTH
                day = 15
            }
        }
    }

    @Test
    @DisplayName("CRUD lifecycle for subscription")
    fun subscriptionCrudLifecycle() {
        val baseUrl = "http://localhost:${WireMockSupport.port()}"
        val token = JwtTokenFactory.createToken("user_a", "MERCHANT_123")
        val body =
            createRecurringSubscription {
                user = "user_a"
                merchant = "MERCHANT_123"
                amount = 50.0
                currency = "RUB"
                this.token = token
            }.toJson()

        val createResponse =
            RestAssured.given()
                .baseUri(baseUrl)
                .auth()
                .oauth2(token)
                .contentType("application/json")
                .body(body)
                .post("/api/v1/subscriptions")
        createResponse
            .then()
            .statusCode(201)
            .body(
                JsonSchemaValidator.matchesJsonSchemaInClasspath(
                    "schemas/subscription-created-schema.json"))

        val id = "sub_1"
        RestAssured.given()
            .baseUri(baseUrl)
            .auth()
            .oauth2(token)
            .get("/api/v1/subscriptions/$id")
            .then()
            .statusCode(200)
            .body("merchantId", equalTo("MERCHANT_123"))

        RestAssured.given()
            .baseUri(baseUrl)
            .auth()
            .oauth2(token)
            .body("{\"status\":\"PAUSED\"}")
            .put("/api/v1/subscriptions/$id")
            .then()
            .statusCode(200)
            .body("status", equalTo("PAUSED"))

        RestAssured.given()
            .baseUri(baseUrl)
            .auth()
            .oauth2(token)
            .delete("/api/v1/subscriptions/$id")
            .then()
            .statusCode(204)
    }

    @Test
    @DisplayName("Negative amount returns 400")
    fun negativeAmountReturns400() {
        val baseUrl = "http://localhost:${WireMockSupport.port()}"
        val token = JwtTokenFactory.createToken("user_a", "MERCHANT_123")
        RestAssured.given()
            .baseUri(baseUrl)
            .auth()
            .oauth2(token)
            .contentType("application/json")
            .body("""{"userId":"user_a","merchantId":"M1","amount":-1,"currency":"RUB"}""")
            .post("/api/v1/subscriptions")
            .then()
            .statusCode(400)
    }

    @Test
    @DisplayName("API response time is under p95 threshold")
    fun apiResponseTimeUnderThreshold() {
        val baseUrl = "http://localhost:${WireMockSupport.port()}"
        val token = JwtTokenFactory.createToken("user_a", "MERCHANT_123")
        RestAssured.given()
            .baseUri(baseUrl)
            .auth()
            .oauth2(token)
            .get("/api/v1/subscriptions/sub_1")
            .then()
            .time(lessThan(500L))
    }

}
