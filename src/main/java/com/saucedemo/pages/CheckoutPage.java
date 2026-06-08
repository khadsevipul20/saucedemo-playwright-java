package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;

public class CheckoutPage extends BasePage {

    private final Locator firstNameInput;
    private final Locator lastNameInput;
    private final Locator postalCodeInput;
    private final Locator continueButton;
    private final Locator finishButton;
    private final Locator errorMessage;
    private final Locator summaryTotal;
    private final Locator confirmationHeader;

    public CheckoutPage(Page page) {
        super(page);
        this.firstNameInput = page.getByLabel("First Name");
        this.lastNameInput = page.getByLabel("Last Name");
        this.postalCodeInput = page.getByLabel("Zip/Postal Code");
        this.continueButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue"));
        this.finishButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Finish"));
        this.errorMessage = page.locator("[data-test=\"error\"]");
        this.summaryTotal = page.locator(".summary_total_label");
        this.confirmationHeader = page.locator(".complete-header");
    }

    public void fillCheckoutInfo(String firstName, String lastName, String postalCode) {
        logger.info("Filling checkout info: firstName={}, lastName={}, postalCode={}", firstName, lastName, postalCode);
        fillField(firstNameInput, firstName);
        fillField(lastNameInput, lastName);
        fillField(postalCodeInput, postalCode);
        logger.info("Checkout info filled");
    }

    public void clickContinue() {
        logger.info("Clicking Continue button and waiting for page load");
        continueButton.click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        logger.info("Continue clicked and page loaded");
    }

    public void clickFinish() {
        logger.info("Clicking Finish button and waiting for page load");
        finishButton.click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        logger.info("Finish clicked and page loaded");
    }

    public String getErrorMessage() {
        logger.info("Retrieving checkout error message");
        String text = getElementText(errorMessage);
        logger.info("Checkout error message: {}", text);
        return text;
    }

    public boolean isErrorDisplayed() {
        logger.info("Checking if checkout error is displayed");
        boolean visible = isElementVisible(errorMessage);
        logger.info("Checkout error displayed: {}", visible);
        return visible;
    }

    public String getOrderTotal() {
        logger.info("Getting order total summary text");
        String total = getElementText(summaryTotal);
        logger.info("Order total text: {}", total);
        return total;
    }

    public boolean isOrderConfirmed() {
        logger.info("Checking if order is confirmed");
        boolean confirmed = "Thank you for your order!".equals(getElementText(confirmationHeader));
        logger.info("Order confirmed: {}", confirmed);
        return confirmed;
    }

    public boolean isCheckoutInfoPageDisplayed() {
        logger.info("Checking if checkout info page is displayed");
        boolean displayed = getUrl().contains("checkout-step-one");
        logger.info("Checkout info page displayed: {}", displayed);
        return displayed;
    }

    public boolean isCheckoutOverviewPageDisplayed() {
        logger.info("Checking if checkout overview page is displayed");
        boolean displayed = getUrl().contains("checkout-step-two");
        logger.info("Checkout overview page displayed: {}", displayed);
        return displayed;
    }
}
