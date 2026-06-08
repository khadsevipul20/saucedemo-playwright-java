package com.saucedemo.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NavBarComponent {

    private final Logger logger;
    private final Locator menuButton;
    private final Locator cartIcon;
    private final Locator cartBadge;
    private final Locator logoutLink;
    private final Locator resetAppLink;

    public NavBarComponent(Page page) {
        this.logger = LogManager.getLogger(getClass());
        this.menuButton = page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Open Menu"));       
        this.cartIcon = page.locator(".shopping_cart_link");
        this.cartBadge = page.locator(".shopping_cart_badge");
        this.logoutLink = page.getByText("Logout");
        this.resetAppLink = page.getByText("Reset App State");
    }

    public void openMenu() {
        logger.info("Opening navigation menu");
        menuButton.click();
        logger.info("Navigation menu opened");
    }

    public void logout() {
        logger.info("Logging out via nav bar");
        openMenu();
        logoutLink.click();
        logger.info("Logout completed");
    }

    public void goToCart() {
        logger.info("Navigating to cart via cart icon");
        cartIcon.click();
        logger.info("Cart icon clicked");
    }

    public int getCartCount() {
        logger.info("Retrieving cart count badge");
        if (!cartBadge.isVisible()) {
            logger.info("Cart badge is not visible, returning 0");
            return 0;
        }
        String text = cartBadge.textContent();
        int count = 0;
        try {
            count = text == null ? 0 : Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            logger.warn("Unable to parse cart badge count from '{}', defaulting to 0", text, e);
        }
        logger.info("Cart count returned: {}", count);
        return count;
    }

    public boolean isCartBadgeVisible() {
        logger.info("Checking cart badge visibility");
        boolean visible = cartBadge.isVisible();
        logger.info("Cart badge visible: {}", visible);
        return visible;
    }

    public void resetAppState() {
        logger.info("Resetting app state via nav bar");
        openMenu();
        resetAppLink.click();
        logger.info("Reset App State action triggered");
    }
}
