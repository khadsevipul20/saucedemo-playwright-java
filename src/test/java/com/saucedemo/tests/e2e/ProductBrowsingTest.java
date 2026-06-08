package com.saucedemo.tests.e2e;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.ConfigReader;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class ProductBrowsingTest extends BaseTest {

    private final ThreadLocal<LoginPage> loginPage = new ThreadLocal<>();
    private final ThreadLocal<InventoryPage> inventoryPage = new ThreadLocal<>();
    private final ThreadLocal<CartPage> cartPage = new ThreadLocal<>();
    private final ConfigReader config = ConfigReader.getInstance();

    @BeforeMethod(alwaysRun = true)
    protected void setupPages() {
        loginPage.set(new LoginPage(getPage()));
        inventoryPage.set(new InventoryPage(getPage()));
        cartPage.set(new CartPage(getPage()));
    }

    @Test(groups = {"regression", "e2e"}, description = "Browse products, add two items to cart, and verify cart contents")
    public void testBrowseProductsAndAddMultipleItemsToCart() {
        logger.info("Starting testBrowseProductsAndAddMultipleItemsToCart");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());
        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed after login.");

        List<String> products = inventoryPage.get().getProductNames();
        Assert.assertTrue(products.size() >= 2, "At least two products should be available to add to cart.");

        String firstProduct = products.get(0);
        String secondProduct = products.get(1);
        inventoryPage.get().addProductToCartByName(firstProduct);
        inventoryPage.get().addProductToCartByName(secondProduct);

        Assert.assertTrue(inventoryPage.get().navBar.isCartBadgeVisible(), "Cart badge should be visible after adding items.");
        Assert.assertEquals(inventoryPage.get().navBar.getCartCount(), 2, "Cart badge count should reflect two items.");

        inventoryPage.get().navBar.goToCart();
        Assert.assertTrue(cartPage.get().isCartPageDisplayed(), "The cart page should be displayed after clicking the cart icon.");
        Assert.assertTrue(cartPage.get().isProductInCart(firstProduct), "The first selected product should appear in the cart.");
        Assert.assertTrue(cartPage.get().isProductInCart(secondProduct), "The second selected product should appear in the cart.");
    }
}
