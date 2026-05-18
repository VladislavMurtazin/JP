package com.payflow.qa.integration.db;

import static org.assertj.core.api.Assertions.assertThat;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Epic("Recurring Payments")
@Feature("Database")
@Execution(ExecutionMode.CONCURRENT)
class SubscriptionDbTest extends DbTestBase {

  @Test
  @DisplayName("Subscription persisted with ACTIVE status")
  void subscriptionPersistedWithActiveStatus() throws Exception {
    try (var conn = POSTGRES.createConnection("")) {
      var repo = new SubscriptionRepository(conn);
      repo.insert("sub_db_1", "user_a", "MERCHANT_123", 99.99, "RUB");
      assertThat(repo.findStatusByExternalId("sub_db_1")).contains("ACTIVE");
    }
  }
}
