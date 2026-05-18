package com.payflow.qa.ui.model;

import java.time.LocalDate;

/** Immutable test data for UI scenarios. */
public record RecurringPaymentData(
    String amount, String currency, String startDate, String dayOfMonth) {

  public static RecurringPaymentData validMonthly() {
    return new RecurringPaymentData(
        "99.99", "RUB", LocalDate.now().plusMonths(1).toString(), "15");
  }
}
