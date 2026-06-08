package com.saucedemo.tests.e2e;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.ConfigReader;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class CartEdgeCasesTest extends BaseTest {

    private final ThreadLocal<LoginPage> loginPage = new ThreadLocal<>();
    private final ThreadLocal<InventoryPage> inventoryPage = new ThreadLocal<>();
    private final ThreadLocal<CartPage> cartPage = new ThreadLocal<>();
    private final ThreadLocal<CheckoutPage> checkoutPage = new ThreadLocal<>();
    private final ConfigReader config = ConfigReader.getInstance();

    @BeforeMethod(alwaysRun = true)
    protected void setupPages() {
        loginPage.set(new LoginPage(getPage()));
        inventoryPage.set(new InventoryPage(getPage()));
        cartPage.set(new CartPage(getPage()));
        checkoutPage.set(new CheckoutPage(getPage()));
    }

    @Test(groups = {"regression", "edgecase"}, description = "Attempt checkout with an empty cart and verify empty cart behavior")
    public void testEmptyCartCheckoutShowsNoItems() {
        logger.info("Starting testEmptyCartCheckoutShowsNoItems");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        inventoryPage.get().navBar.goToCart();
        Assert.assertTrue(cartPage.get().isCartPageDisplayed(), "Cart page should be displayed.");
        Assert.assertEquals(cartPage.get().getCartItemCount(), 0, "Empty cart should contain zero items.");

        cartPage.get().clickCheckout();
        Assert.assertTrue(checkoutPage.get().isCheckoutInfoPageDisplayed(), "Checkout page should still load for empty cart checkout.");
        Assert.assertEquals(cartPage.get().getCartItemCount(), 0, "The cart should remain empty after checkout is initiated.");
    }

    @Test(groups = {"regression", "edgecase"}, description = "Verify duplicate item addition is prevented by the UI")
    public void testDuplicateItemAdditionIsPrevented() {
        logger.info("Starting testDuplicateItemAdditionIsPrevented");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        List<String> products = inventoryPage.get().getProductNames();
        Assert.assertFalse(products.isEmpty(), "Inventory must contain at least one product.");

        String productName = products.get(0);
        inventoryPage.get().addProductToCartByName(productName);

        Assert.assertEquals(inventoryPage.get().navBar.getCartCount(), 1, "Cart count should be one after adding a product.");
        Assert.assertEquals(inventoryPage.get().getProductButtonText(productName), "Remove", "The product should show a remove button after being added.");

        inventoryPage.get().clickProductActionButton(productName);
        Assert.assertEquals(inventoryPage.get().getProductButtonText(productName), "Add to cart", "Clicking the action button again should toggle back to Add to cart.");
        Assert.assertEquals(inventoryPage.get().navBar.getCartCount(), 0, "Cart count should return to zero after toggling removal.");
    }

    @Test(groups = {"regression", "edgecase"}, description = "Validate session invalidation after logout and direct inventory navigation")
    public void testSessionInvalidationAfterLogout() {
        logger.info("Starting testSessionInvalidationAfterLogout");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        inventoryPage.get().navBar.logout();
        Assert.assertTrue(loginPage.get().isLoginPageDisplayed(), "Login page should display after logout.");

        getPage().navigate(config.getBaseUrl() + "/inventory.html");
        Assert.assertTrue(loginPage.get().isLoginPageDisplayed(), "Direct inventory access after logout should redirect to login.");
    }

    @Test(groups = {"regression", "edgecase"}, description = "Verify checkout form validation prevents invalid checkout details")
    public void testCheckoutWithEmptyPostalCodeShowsError() {
        logger.info("Starting testCheckoutWithEmptyPostalCodeShowsError");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());

        List<String> products = inventoryPage.get().getProductNames();
        Assert.assertFalse(products.isEmpty(), "Inventory should contain at least one product.");

        inventoryPage.get().addProductToCartByName(products.get(0));
        inventoryPage.get().navBar.goToCart();
        cartPage.get().clickCheckout();

        checkoutPage.get().fillCheckoutInfo("", "", "");
        checkoutPage.get().clickContinue();

        Assert.assertTrue(checkoutPage.get().isErrorDisplayed(), "Checkout form should display an error when required fields are empty.");
        Assert.assertTrue(checkoutPage.get().getErrorMessage().contains("Error:"), "The error message should appear for invalid checkout input.");
    }
}
