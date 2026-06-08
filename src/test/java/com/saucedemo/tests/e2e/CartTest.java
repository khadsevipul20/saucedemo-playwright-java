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

public class CartTest extends BaseTest {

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

    @Test(groups = {"regression", "e2e"}, description = "Validate cart content and remove item functionality")
    public void testCartDisplaysAddedItemsAndAllowsRemoval() {
        logger.info("Starting testCartDisplaysAddedItemsAndAllowsRemoval");
        loginPage.get().navigateToLoginPage();
        loginPage.get().login(config.getStandardUser(), config.getPassword());
        Assert.assertTrue(inventoryPage.get().isInventoryPageDisplayed(), "Inventory page should be displayed after login.");

        List<String> products = inventoryPage.get().getProductNames();
        Assert.assertFalse(products.isEmpty(), "At least one inventory product should be available.");

        String productName = products.get(0);
        inventoryPage.get().addProductToCartByName(productName);
        Assert.assertEquals(inventoryPage.get().navBar.getCartCount(), 1, "Cart count should update after adding one item.");

        inventoryPage.get().navBar.goToCart();
        Assert.assertTrue(cartPage.get().isCartPageDisplayed(), "Cart page should be displayed after navigating to cart.");
        Assert.assertTrue(cartPage.get().isProductInCart(productName), "Added product should appear in the cart.");

        cartPage.get().removeItem(productName);
        Assert.assertEquals(cartPage.get().getCartItemCount(), 0, "Cart item count should be zero after removing the item.");
    }
}
