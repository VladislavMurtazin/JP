package com.payflow.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.payflow.qa.config.AppConfig;
import com.payflow.qa.ui.pages.locators.RecurringFormLocators;
import java.time.Duration;

/** Page Object interface — actions on recurring payment form. */
public interface RecurringPaymentPage {

  void open();

  void fillAmount(String amount);

  void selectCurrency(String currency);

  void fillStartDate(String isoDate);

  void fillDayOfMonth(String day);

  void submit();

  void waitForSuccess();

  Locator pageTitle();

  Locator errorBanner();

  boolean isSuccessDisplayed();
}
