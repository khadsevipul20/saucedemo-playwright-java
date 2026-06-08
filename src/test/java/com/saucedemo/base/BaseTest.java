package com.saucedemo.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.saucedemo.config.BrowserFactory;
import com.saucedemo.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class BaseTest {

    protected final ThreadLocal<Playwright> playwright = new ThreadLocal<>();
    protected final ThreadLocal<Browser> browser = new ThreadLocal<>();
    protected final ThreadLocal<BrowserContext> context = new ThreadLocal<>();
    protected final ThreadLocal<Page> page = new ThreadLocal<>();
    protected final Logger logger = LogManager.getLogger(getClass());

    @BeforeSuite(alwaysRun = true)
    protected void setupSuite() {
        ConfigReader config = ConfigReader.getInstance();
        logger.info("Starting test suite");
        logger.info("Base URL: {}", config.getBaseUrl());
        logger.info("Browser: {}", config.getBrowser());
        logger.info("Headless: {}", config.isHeadless());
    }

    @BeforeMethod(alwaysRun = true)
    protected void setUp(ITestContext testContext) {
        logger.info("Setting up browser for test: {}", testContext.getName());
        Browser createdBrowser = BrowserFactory.createBrowser();
        BrowserContext createdContext = BrowserFactory.createContext(createdBrowser);
        Page createdPage = BrowserFactory.createPage(createdContext);
        playwright.set(BrowserFactory.getPlaywright());
        browser.set(createdBrowser);
        context.set(createdContext);
        page.set(createdPage);
        createdPage.navigate(ConfigReader.getInstance().getBaseUrl());
        logger.info("Navigated to: {}", createdPage.url());
        logger.info("Browser setup completed for test: {}", testContext.getName());
    }

    @AfterMethod(alwaysRun = true)
    protected void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        if (ITestResult.FAILURE == result.getStatus()) {
            logger.error("Test failed: {}. Capturing screenshot.", testName);
            takeScreenshot(testName);
        }

        BrowserFactory.closeAll();
        playwright.remove();
        browser.remove();
        context.remove();
        page.remove();

        String status = switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASSED";
            case ITestResult.FAILURE -> "FAILED";
            case ITestResult.SKIP -> "SKIPPED";
            default -> "UNKNOWN";
        };
        logger.info("Test {} finished with status: {}", testName, status);
    }

    @AfterSuite(alwaysRun = true)
    protected void tearDownSuite() {
        logger.info("Test suite execution completed.");
    }

    protected Page getPage() {
        return page.get();
    }

    protected void takeScreenshot(String testName) {
        if (page.get() == null) {
            logger.warn("Cannot take screenshot because page is not initialized.");
            return;
        }

        String screenshotDir = ConfigReader.getInstance().getScreenshotDir();
        Path screenshotPath = Paths.get(screenshotDir, String.format("%s_%s.png",
                testName,
                new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())));
        try {
            Files.createDirectories(screenshotPath.getParent());
            page.get().screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));
            logger.info("Saved screenshot to {}", screenshotPath);
        } catch (IOException e) {
            logger.error("Unable to save screenshot {}", screenshotPath, e);
        }
    }
}