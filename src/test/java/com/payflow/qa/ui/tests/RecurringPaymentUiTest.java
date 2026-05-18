package com.payflow.qa.ui.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.payflow.qa.BaseTest;
import com.payflow.qa.config.SutBootstrap;
import com.payflow.qa.testit.TmsLink;
import com.payflow.qa.ui.model.RecurringPaymentData;
import com.payflow.qa.ui.steps.Actor;
import com.payflow.qa.ui.steps.RecurringTasks;
import com.payflow.qa.ui.support.PlaywrightSession;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@Epic("Recurring Payments")
@Feature("UI")
@Tag("ui")
@Execution(ExecutionMode.SAME_THREAD)
class RecurringPaymentUiTest extends BaseTest {

  private PlaywrightSession session;
  private Actor merchant;

  @BeforeAll
  static void startSut() {
    SutBootstrap.ensureStarted();
  }

  @BeforeEach
  void setUp() {
    session = new PlaywrightSession();
    merchant = new Actor("Merchant Admin", session.page());
  }

  @AfterEach
  void tearDown() {
    if (session != null) {
      session.close();
    }
  }

  @Test
  @TmsLink("TC-RP-101")
  @Story("Create subscription")
  @DisplayName("Merchant can create monthly recurring payment")
  void merchantCanCreateMonthlyRecurringPayment() {
    RecurringTasks.createRecurringPayment(merchant, RecurringPaymentData.validMonthly());
    assertThat(merchant.recurringPage().pageTitle()).hasText("Subscription created");
  }

  @Test
  @Story("Validation")
  @DisplayName("Shows error when amount is negative")
  void showsErrorWhenAmountIsNegative() {
    RecurringTasks.submitInvalidRecurringPayment(
        merchant, new RecurringPaymentData("-10", "RUB", "2026-06-15", "15"));
    assertThat(merchant.recurringPage().errorBanner()).isVisible();
    assertThat(merchant.recurringPage().errorBanner()).containsText("positive");
  }

  @Test
  @Story("Validation")
  @DisplayName("Shows error when start date is invalid")
  void showsErrorWhenStartDateInvalid() {
    RecurringTasks.submitInvalidRecurringPayment(
        merchant, new RecurringPaymentData("50", "RUB", "2019-01-01", "15"));
    assertThat(merchant.recurringPage().errorBanner()).isVisible();
    assertThat(merchant.recurringPage().errorBanner()).containsText("Invalid start date");
  }

  @Test
  @Story("Validation")
  @DisplayName("Shows error when required fields are empty")
  void showsErrorWhenRequiredFieldsEmpty() {
    RecurringTasks.submitEmptyForm(merchant);
    assertThat(merchant.recurringPage().errorBanner()).isVisible();
    assertThat(merchant.recurringPage().errorBanner()).containsText("required");
  }

  @Test
  @Story("Performance")
  @DisplayName("Subscription list with 100+ items loads without blocking UI")
  void listWithManyItemsDoesNotBlockUi() {
    merchant.recurringPage().open();
    long start = System.currentTimeMillis();
    assertThat(merchant.rawPage().locator("[data-testid='subscription-list'] li"))
        .hasCount(120, new com.microsoft.playwright.assertions.LocatorAssertions.HasCountOptions().setTimeout(15_000));
    long elapsed = System.currentTimeMillis() - start;
    Allure.parameter("listLoadMs", elapsed);
    org.assertj.core.api.Assertions.assertThat(elapsed).isLessThan(5000L);
  }
}
