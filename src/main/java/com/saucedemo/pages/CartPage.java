package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.saucedemo.components.NavBarComponent;

import java.util.List;
import java.util.stream.Collectors;

public class CartPage extends BasePage {

    public final NavBarComponent navBar;

    private final Locator cartItems;
    private final Locator checkoutButton;
    private final Locator continueShoppingButton;
    private final Locator cartItemNames;

    public CartPage(Page page) {
        super(page);
        this.navBar = new NavBarComponent(page);
        this.cartItems = page.locator(".cart_item");
        this.checkoutButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Checkout"));
        this.continueShoppingButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Continue Shopping"));
        this.cartItemNames = page.locator(".inventory_item_name");
    }

    public boolean isCartPageDisplayed() {
        logger.info("Checking if cart page is displayed (URL contains /cart)");
        boolean displayed = getUrl().contains("/cart");
        logger.info("isCartPageDisplayed: {}", displayed);
        return displayed;
    }

    public int getCartItemCount() {
        logger.info("Getting cart item count");
        int count = cartItems.count();
        logger.info("Cart item count: {}", count);
        return count;
    }

    public List<String> getCartItemNames() {
        logger.info("Getting cart item names");
        List<String> names = cartItemNames.all().stream()
                .map(locator -> {
                    String t = locator.textContent();
                    return t == null ? "" : t.trim();
                })
                .collect(Collectors.toList());
        logger.info("Cart item names: {}", names);
        return names;
    }

    public boolean isProductInCart(String productName) {
        logger.info("Checking if product is in cart: {}", productName);
        boolean present = cartItems.filter(new Locator.FilterOptions().setHasText(productName)).count() > 0;
        logger.info("Product '{}' present in cart: {}", productName, present);
        return present;
    }

    public void clickCheckout() {
        logger.info("Clicking Checkout and waiting for navigation");
        checkoutButton.click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        logger.info("Checkout clicked and navigation/load completed");
    }

    public void continueShopping() {
        logger.info("Clicking Continue Shopping");
        continueShoppingButton.click();
        logger.info("Continue Shopping clicked");
    }

    public void removeItem(String productName) {
        logger.info("Removing item from cart: {}", productName);
        Locator item = cartItems.filter(new Locator.FilterOptions().setHasText(productName)).first();
        item.locator("button:has-text(\"Remove\")").click();
        logger.info("Remove clicked for product: {}", productName);
    }
}
