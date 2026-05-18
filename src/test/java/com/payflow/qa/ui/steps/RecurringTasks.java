package com.payflow.qa.ui.steps;

import com.payflow.qa.ui.model.RecurringPaymentData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Screenplay Tasks — business-level actions. */
public final class RecurringTasks {

  private static final Logger LOG = LoggerFactory.getLogger(RecurringTasks.class);

  private RecurringTasks() {}

  public static void createRecurringPayment(Actor actor, RecurringPaymentData data) {
    LOG.info("Actor {} creates recurring payment: {}", actor.name(), data);
    var page = actor.recurringPage();
    page.open();
    page.fillAmount(data.amount());
    page.selectCurrency(data.currency());
    page.fillStartDate(data.startDate());
    page.fillDayOfMonth(data.dayOfMonth());
    page.submit();
  }

  public static void openForm(Actor actor) {
    actor.recurringPage().open();
  }

  public static void submitEmptyForm(Actor actor) {
    actor.recurringPage().open();
    actor.recurringPage().submit();
  }
}
