package com.payflow.qa.dsl

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.restassured.RestAssured
import io.restassured.http.ContentType
import org.hamcrest.Matchers.notNullValue

enum class SchedulePeriod { DAY, WEEK, MONTH, YEAR }

data class Schedule(
    var every: SchedulePeriod = SchedulePeriod.MONTH,
    var day: Int = 1
)

class SubscriptionBuilder {
    var user: String = ""
    var merchant: String = ""
    var amount: Double = 0.0
    var currency: String = "RUB"
    var token: String = ""
    private var schedule: Schedule = Schedule()

    fun schedule(block: Schedule.() -> Unit) {
        schedule = Schedule().apply(block)
    }

    fun build(): SubscriptionRequest =
        SubscriptionRequest(
            userId = user,
            merchantId = merchant,
            amount = amount,
            currency = currency,
            schedule = schedule,
            token = token
        )
}

data class SubscriptionRequest(
    val userId: String,
    val merchantId: String,
    val amount: Double,
    val currency: String,
    val schedule: Schedule,
    val token: String
) {
    private val mapper = jacksonObjectMapper()

    fun toJson(): String =
        mapper.writeValueAsString(
            mapOf(
                "userId" to userId,
                "merchantId" to merchantId,
                "amount" to amount,
                "currency" to currency,
                "schedule" to
                    mapOf(
                        "every" to schedule.every.name,
                        "day" to schedule.day
                    )
            )
        )
}

fun createRecurringSubscription(block: SubscriptionBuilder.() -> Unit): SubscriptionRequest {
    val builder = SubscriptionBuilder()
    builder.block()
    return builder.build()
}

fun createRecurringSubscriptionAndPost(
    apiBaseUrl: String,
    block: SubscriptionBuilder.() -> Unit
) {
    val request = createRecurringSubscription(block)
    RestAssured.given()
        .baseUri(apiBaseUrl)
        .auth()
        .oauth2(request.token)
        .contentType(ContentType.JSON)
        .body(request.toJson())
        .`when`()
        .post("/api/v1/subscriptions")
        .then()
        .statusCode(201)
        .body("id", notNullValue())
}
