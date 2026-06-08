package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage extends BasePage {

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorMessage;

    public LoginPage(Page page) {
        super(page);
        this.usernameInput = page.getByLabel("Username");
        this.passwordInput = page.getByLabel("Password");
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorMessage = page.locator("[data-test=\"error\"]");
    }

    public void navigateToLoginPage() {
        logger.info("Navigating to login page");
        navigate("");
        logger.info("Navigated to login page");
    }

    public void login(String username, String password) {
        logger.info("Attempting login with username={}", username);
        fillField(usernameInput, username);
        fillField(passwordInput, password);
        clickElement(loginButton);
        logger.info("Login action submitted");
    }

    public String getErrorMessage() {
        logger.info("Retrieving login error message");
        String text = getElementText(errorMessage);
        logger.info("Login error message found: {}", text);
        return text;
    }

    public boolean isErrorDisplayed() {
        logger.info("Checking whether error message is displayed");
        boolean visible = isElementVisible(errorMessage);
        logger.info("Error displayed: {}", visible);
        return visible;
    }

    public boolean isLoginPageDisplayed() {
        logger.info("Checking whether login page is displayed via login button visibility");
        boolean visible = isElementVisible(loginButton);
        logger.info("Login page displayed: {}", visible);
        return visible;
    }
}
