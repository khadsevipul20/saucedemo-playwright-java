package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.saucedemo.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.microsoft.playwright.options.LoadState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class BasePage {

    protected final Page page;
    protected final Logger logger;

    public BasePage(Page page) {
        this.page = page;
        this.logger = LogManager.getLogger(getClass());
        logger.info("Initialized BasePage for {}", page.url());
    }

    public void navigate(String path) {
        logger.info("Entering navigate(path={})", path);
        String url = ConfigReader.getInstance().getBaseUrl() + path;
        page.navigate(url);
        logger.info("Exiting navigate -> navigated to {}", url);
    }

    public String getTitle() {
        logger.info("Entering getTitle");
        String title = page.title();
        logger.info("Exiting getTitle -> {}", title);
        return title;
    }

    public String getUrl() {
        logger.info("Entering getUrl");
        String url = page.url();
        logger.info("Exiting getUrl -> {}", url);
        return url;
    }

   public void waitForPageLoad() {
        logger.info("Waiting for page load");
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    public boolean isElementVisible(Locator locator) {
        logger.info("Entering isElementVisible");
        boolean visible = locator.isVisible();
        logger.info("Exiting isElementVisible -> {}", visible);
        return visible;
    }

    public void clickElement(Locator locator) {
        logger.info("Clicking element");
        locator.click();
    }

    public void fillField(Locator locator, String value) {
        logger.info("Entering fillField(value={})", value);
        locator.fill("");
        locator.fill(value);
        logger.info("Exiting fillField");
    }

    public String getElementText(Locator locator) {
        logger.info("Entering getElementText");
        String text = locator.textContent();
        String trimmed = text == null ? "" : text.trim();
        logger.info("Exiting getElementText -> {}", trimmed);
        return trimmed;
    }

    public void takeScreenshot(String fileName) {
        logger.info("Entering takeScreenshot(fileName={})", fileName);
        String outputDir = ConfigReader.getInstance().getScreenshotDir();
        Path screenshotsPath = Paths.get(outputDir, "test-output", "screenshots");
        try {
            Files.createDirectories(screenshotsPath);
            page.screenshot(new Page.ScreenshotOptions().setPath(screenshotsPath.resolve(fileName)).setFullPage(true));
            logger.info("Exiting takeScreenshot -> saved to {}", screenshotsPath.resolve(fileName));
        } catch (IOException e) {
            logger.error("Failed to save screenshot {}", fileName, e);
        }
    }
}
