package com.saucedemo.tests.auth;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.ConfigReader;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private final ThreadLocal<LoginPage> loginPage = new ThreadLocal<>();
    private final ThreadLocal<InventoryPage> inventoryPage = new ThreadLocal<>();
    private final ConfigReader config = ConfigReader.getInstance();

    @BeforeMethod(alwaysRun = true)
    protected void setupPages() {
        loginPage.set(new LoginPage(getPage()));
        inventoryPage.set(new InventoryPage(getPage()));
    }

    @Test(groups = {"smoke", "regression"})
    public void testSuccessfulLogin() {
        logger.info("Starting testSuccessfulLogin");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed after successful login.");
        Assert.assertTrue(inventoryPage.get().getUrl().contains("/inventory"), "URL should contain /inventory after successful login.");
    }

    @Test(groups = {"regression"})
    public void testLoginWithLockedUser() {
        logger.info("Starting testLoginWithLockedUser");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getLockedUser(), config.getPassword());

        Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error message should be displayed for locked out user.");
        Assert.assertTrue(loginPage.get().getErrorMessage().contains("Sorry, this user has been locked out"),
                "Error message should mention the locked out user.");
    }

    @Test(groups = {"regression"})
    public void testLoginWithInvalidPassword() {
        logger.info("Starting testLoginWithInvalidPassword");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), "wrong_password");

        Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error message should be displayed for invalid password.");
        Assert.assertTrue(loginPage.get().getErrorMessage().contains("Username and password do not match"),
                "Error message should mention that username and password do not match.");
    }

    @Test(groups = {"regression"})
    public void testLoginWithEmptyUsername() {
        logger.info("Starting testLoginWithEmptyUsername");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login("", config.getPassword());

        Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error message should be displayed for empty username.");
        Assert.assertTrue(loginPage.get().getErrorMessage().contains("Username is required"),
                "Error message should mention that username is required.");
    }

    @Test(groups = {"regression"})
    public void testLoginWithEmptyPassword() {
        logger.info("Starting testLoginWithEmptyPassword");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), "");

        Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error message should be displayed for empty password.");
        Assert.assertTrue(loginPage.get().getErrorMessage().contains("Password is required"),
                "Error message should mention that password is required.");
    }

    @Test(groups = {"smoke", "regression"})
    public void testLogout() {
        logger.info("Starting testLogout");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed after login.");
        inventoryPage.get().navBar.logout();

        Assert.assertTrue(loginPage.get().isLoginPageDisplayed(), "Login page should be displayed after logout.");
        Assert.assertFalse(loginPage.get().getUrl().contains("/inventory"), "URL should not contain /inventory after logout.");
    }
}
