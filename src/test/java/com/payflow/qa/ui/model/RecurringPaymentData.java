package com.payflow.qa.ui.model;

/** Immutable test data for UI scenarios. */
public record RecurringPaymentData(
    String amount, String currency, String startDate, String dayOfMonth) {

  public static RecurringPaymentData validMonthly() {
    return new RecurringPaymentData("99.99", "RUB", "2026-06-15", "15");
  }
}
