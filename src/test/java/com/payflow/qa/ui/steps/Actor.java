package com.payflow.qa.ui.steps;

import com.microsoft.playwright.Page;
import com.payflow.qa.ui.pages.PlaywrightRecurringPaymentPage;
import com.payflow.qa.ui.pages.RecurringPaymentPage;

/** Screenplay Actor — holds abilities (page) without static state. */
public final class Actor {

  private final String name;
  private final Page playwrightPage;
  private RecurringPaymentPage recurringPage;

  public Actor(String name, Page playwrightPage) {
    this.name = name;
    this.playwrightPage = playwrightPage;
  }

  public String name() {
    return name;
  }

  public RecurringPaymentPage recurringPage() {
    if (recurringPage == null) {
      recurringPage = new PlaywrightRecurringPaymentPage(playwrightPage);
    }
    return recurringPage;
  }

  public Page rawPage() {
    return playwrightPage;
  }
}
