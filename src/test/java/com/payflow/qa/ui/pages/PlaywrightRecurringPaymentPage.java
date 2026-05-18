package com.payflow.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.payflow.qa.config.AppConfig;
import com.payflow.qa.ui.pages.locators.RecurringFormLocators;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Playwright implementation — composition over inheritance. */
public class PlaywrightRecurringPaymentPage implements RecurringPaymentPage {

  private static final Logger LOG = LoggerFactory.getLogger(PlaywrightRecurringPaymentPage.class);

  private final Page page;
  private final Duration timeout;

  public PlaywrightRecurringPaymentPage(Page page) {
    this.page = page;
    this.timeout = AppConfig.getInstance().getDefaultTimeout();
    page.setDefaultTimeout(timeout.toMillis());
  }

  @Override
  public void open() {
    String url = AppConfig.getInstance().getUiBaseUrl();
    LOG.info("Opening recurring form: {}", url);
    page.navigate(url, new Page.NavigateOptions().setWaitUntil(LoadState.DOMCONTENTLOADED));
    page.locator(RecurringFormLocators.FORM).waitFor();
  }

  @Override
  public void fillAmount(String amount) {
    page.locator(RecurringFormLocators.AMOUNT_INPUT).fill(amount);
  }

  @Override
  public void selectCurrency(String currency) {
    page.locator(RecurringFormLocators.CURRENCY_SELECT).selectOption(currency);
  }

  @Override
  public void fillStartDate(String isoDate) {
    page.locator(RecurringFormLocators.START_DATE_INPUT).fill(isoDate);
  }

  @Override
  public void fillDayOfMonth(String day) {
    page.locator(RecurringFormLocators.DAY_INPUT).fill(day);
  }

  @Override
  public void submit() {
    page.locator(RecurringFormLocators.SUBMIT_BUTTON).click();
  }

  @Override
  public Locator pageTitle() {
    return page.locator(RecurringFormLocators.PAGE_TITLE);
  }

  @Override
  public Locator errorBanner() {
    return page.locator(RecurringFormLocators.ERROR_BANNER);
  }

  @Override
  public boolean isSuccessDisplayed() {
    return pageTitle().textContent().contains("created");
  }
}
