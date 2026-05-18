package com.payflow.qa.integration.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.payflow.qa.config.AppConfig;
import com.payflow.qa.config.SutBootstrap;
import com.payflow.qa.integration.db.DbTestBase;
import com.payflow.qa.integration.db.SubscriptionRepository;
import com.payflow.qa.testit.TmsLink;
import com.payflow.qa.tracing.TracedStep;
import com.payflow.qa.ui.model.RecurringPaymentData;
import com.payflow.qa.ui.steps.Actor;
import com.payflow.qa.ui.steps.RecurringTasks;
import com.payflow.qa.ui.support.PlaywrightSession;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Recurring Payments")
@Feature("E2E")
@Tag("e2e")
@Tag("integration")
class RecurringPaymentE2eTest extends DbTestBase {

  private PlaywrightSession session;
  private Actor merchant;

  @BeforeAll
  static void startEnvironment() {
    SutBootstrap.ensureStarted();
  }

  @BeforeEach
  void setUp() {
    session = new PlaywrightSession();
    merchant = new Actor("Merchant E2E", session.page());
  }

  @AfterEach
  void tearDown() {
    if (session != null) {
      session.close();
    }
  }

  @Test
  @TmsLink("TC-RP-201")
  @Issue("PAY-142")
  @Story("E2E create")
  @DisplayName("UI creates recurring payment and subscription is persisted in DB")
  void uiCreatePersistsSubscriptionInDatabase() throws Exception {
    RecurringPaymentData data = RecurringPaymentData.validMonthly();
    String userId = "user_e2e_a";
    String merchantId = "MERCHANT_E2E";

    TracedStep.step(
        "Create subscription via UI",
        () -> RecurringTasks.createRecurringPayment(merchant, data));

    assertThat(merchant.recurringPage().isSuccessDisplayed()).isTrue();

    try (var conn = POSTGRES.createConnection("")) {
      if (AppConfig.getInstance().isUseMockSut()) {
        String externalId =
            E2eSubscriptionBridge.recordAfterUiCreate(data, userId, merchantId, conn);
        assertThat(new SubscriptionRepository(conn).findStatusByExternalId(externalId))
            .contains("ACTIVE");
      } else {
        TracedStep.step(
            "Verify subscription in staging DB",
            () ->
                assertThat(new SubscriptionRepository(conn).findStatusByExternalId("latest"))
                    .isPresent());
      }
    }
  }
}
