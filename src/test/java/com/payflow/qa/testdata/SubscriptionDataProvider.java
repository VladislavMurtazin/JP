package com.payflow.qa.testdata;

import java.util.UUID;
import net.datafaker.Faker;

/** Generates unique test data per test — no shared static mutable state. */
public final class SubscriptionDataProvider {

  private final Faker faker = new Faker();

  public String uniqueUserId() {
    return "user_" + UUID.randomUUID().toString().substring(0, 8);
  }

  public String merchantId() {
    return "MERCHANT_" + faker.number().digits(6);
  }

  public double validAmount() {
    return faker.number().randomDouble(2, 10, 500);
  }

  public String currency() {
    return faker.options().option("RUB", "USD", "EUR");
  }
}
