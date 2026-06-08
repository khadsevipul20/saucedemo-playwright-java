package com.saucedemo.tests.auth;

import com.saucedemo.base.BaseTest;
import com.saucedemo.dataproviders.CredentialsDataProvider;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DataDrivenLoginTest extends BaseTest {

    private final ThreadLocal<LoginPage> loginPage = new ThreadLocal<>();
    private final ThreadLocal<InventoryPage> inventoryPage = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    protected void setupPages() {
        loginPage.set(new LoginPage(getPage()));
        inventoryPage.set(new InventoryPage(getPage()));
    }

    @Test(groups = {"regression", "datadriven"}, description = "Data driven login with multiple credentials", dataProvider = "loginCredentials", dataProviderClass = CredentialsDataProvider.class)
    public void testLoginWithMultipleCredentials(String username, String password, String expectedResult, String description) {
        logger.info("Running data-driven login iteration: {}", description);
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(username, password);

        switch (expectedResult) {
            case "success" -> {
                Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed for successful login.");
            }
            case "locked" -> {
                Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error should be displayed for locked out user.");
                Assert.assertTrue(loginPage.get().getErrorMessage().contains("locked out"), "Error message should include 'locked out'.");
            }
            case "invalid" -> {
                Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error should be displayed for invalid credentials.");
                Assert.assertTrue(loginPage.get().getErrorMessage().contains("do not match"), "Error message should include 'do not match'.");
            }
            case "empty_user" -> {
                Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error should be displayed for empty username.");
                Assert.assertTrue(loginPage.get().getErrorMessage().contains("Username is required"), "Error message should include 'Username is required'.");
            }
            case "empty_password" -> {
                Assert.assertTrue(loginPage.get().isErrorDisplayed(), "Error should be displayed for empty password.");
                Assert.assertTrue(loginPage.get().getErrorMessage().contains("Password is required"), "Error message should include 'Password is required'.");
            }
            default -> throw new IllegalArgumentException("Unexpected expectedResult value: " + expectedResult);
        }
    }

    @Test(groups = {"regression", "datadriven"}, description = "All valid users can login", dataProvider = "validCredentials", dataProviderClass = CredentialsDataProvider.class)
    public void testAllValidUsersCanLogin(String username, String password, String expectedResult, String description) {
        logger.info("Running valid credential login test: {}", description);
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(username, password);

        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed for valid credentials.");
    }
}
