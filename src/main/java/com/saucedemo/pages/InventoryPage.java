package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.saucedemo.components.NavBarComponent;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryPage extends BasePage {

    public final NavBarComponent navBar;

    private final Locator inventoryItems;
    private final Locator sortDropdown;
    private final Locator pageTitle;

    public InventoryPage(Page page) {
        super(page);
        this.navBar = new NavBarComponent(page);
        this.inventoryItems = page.locator(".inventory_item");
        this.sortDropdown = page.locator("[data-test=\"product_sort_container\"]");
        this.pageTitle = page.locator(".title");
    }

    public boolean isInventoryPageDisplayed() {
        logger.info("Checking whether inventory page is displayed");
        String title = getElementText(pageTitle);
        boolean displayed = "Products".equals(title);
        logger.info("Inventory page displayed: {}", displayed);
        return displayed;
    }

    public int getProductCount() {
        logger.info("Getting inventory product count");
        int count = inventoryItems.count();
        logger.info("Inventory product count: {}", count);
        return count;
    }

    public List<String> getProductNames() {
        logger.info("Getting inventory product names");
        List<String> names = inventoryItems.all().stream()
                .map(item -> item.locator(".inventory_item_name").textContent())
                .map(text -> text == null ? "" : text.trim())
                .collect(Collectors.toList());
        logger.info("Inventory product names retrieved: {}", names);
        return names;
    }

    public void addProductToCartByName(String productName) {
        logger.info("Adding product to cart by name={}", productName);
        Locator product = inventoryItems.filter(new Locator.FilterOptions().setHasText(productName)).first();
        product.locator("button:has-text(\"Add to cart\")").click();
        logger.info("Added product to cart: {}", productName);
    }

    public void removeProductFromCartByName(String productName) {
        logger.info("Removing product from cart by name={}", productName);
        Locator product = inventoryItems.filter(new Locator.FilterOptions().setHasText(productName)).first();
        product.locator("button:has-text(\"Remove\")").click();
        logger.info("Removed product from cart: {}", productName);
    }

    public String getProductButtonText(String productName) {
        logger.info("Getting action button text for product={}", productName);
        Locator product = inventoryItems.filter(new Locator.FilterOptions().setHasText(productName)).first();
        String buttonText = product.locator("button").textContent();
        String trimmed = buttonText == null ? "" : buttonText.trim();
        logger.info("Product button text for {}: {}", productName, trimmed);
        return trimmed;
    }

    public void clickProductActionButton(String productName) {
        logger.info("Clicking product action button for {}", productName);
        Locator product = inventoryItems.filter(new Locator.FilterOptions().setHasText(productName)).first();
        Locator actionButton = product.locator("button").first();
        actionButton.click();
        logger.info("Clicked product action button for {}", productName);
    }

    public void sortProductsBy(String option) {
        logger.info("Sorting products by option={}", option);
        sortDropdown.selectOption(option);
        logger.info("Products sorted by {}", option);
    }

    public String getFirstProductPrice() {
        logger.info("Getting price text for first product");
        String price = inventoryItems.first().locator(".inventory_item_price").textContent();
        String trimmed = price == null ? "" : price.trim();
        logger.info("First product price: {}", trimmed);
        return trimmed;
    }
}
