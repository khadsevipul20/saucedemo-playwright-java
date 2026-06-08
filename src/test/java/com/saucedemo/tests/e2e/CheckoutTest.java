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

public class CheckoutTest extends BaseTest {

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

    @Test(groups = {"regression", "e2e"}, description = "Complete checkout flow from product selection to order confirmation")
    public void testCompleteCheckoutFlow() {
        logger.info("Starting testCompleteCheckoutFlow");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());
        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed after login.");

        List<String> products = inventoryPage.get().getProductNames();
        Assert.assertFalse(products.isEmpty(), "Inventory should contain at least one product.");

        String productToPurchase = products.get(0);
        inventoryPage.get().addProductToCartByName(productToPurchase);
        Assert.assertEquals(inventoryPage.get().navBar.getCartCount(), 1, "Cart count should reflect one added product.");

        inventoryPage.get().navBar.goToCart();
        Assert.assertTrue(cartPage.get().isCartPageDisplayed(), "Cart page should be displayed after navigating to cart.");
        Assert.assertTrue(cartPage.get().isProductInCart(productToPurchase), "Selected product should be present in the cart.");

        cartPage.get().clickCheckout();
        Assert.assertTrue(checkoutPage.get().isCheckoutInfoPageDisplayed(), "Checkout information page should be displayed.");

        checkoutPage.get().fillCheckoutInfo("Test", "User", "12345");
        checkoutPage.get().clickContinue();
        Assert.assertTrue(checkoutPage.get().isCheckoutOverviewPageDisplayed(), "Checkout overview page should be displayed after submitting user details.");
        Assert.assertTrue(checkoutPage.get().getOrderTotal().contains("Total:"), "Order total summary should be shown on the checkout overview.");

        checkoutPage.get().clickFinish();
        Assert.assertTrue(checkoutPage.get().isOrderConfirmed(), "Order confirmation should be displayed after finishing checkout.");
    }
}
