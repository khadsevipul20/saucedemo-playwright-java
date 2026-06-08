package com.saucedemo.listeners;

import com.microsoft.playwright.Page;
import com.saucedemo.config.BrowserFactory;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ScreenshotListener implements ITestListener {

    private static final Logger logger = LogManager.getLogger(ScreenshotListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        logger.info("Test started: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logger.info("Test succeeded: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testClass = result.getTestClass().getName();
        String testMethod = result.getMethod().getMethodName();
        String fileName = String.format("%s_%s_%d.png", testClass, testMethod, System.currentTimeMillis());
        String relativePath = Paths.get("test-output", "screenshots", testClass).resolve(fileName).toString();

        try {
            Page page = BrowserFactory.getPage();
            if (page == null) {
                logger.warn("Cannot capture screenshot for failed test {}.{} because Page is null.", testClass, testMethod);
                return;
            }

            Path screenshotPath = Paths.get(relativePath);
            Files.createDirectories(screenshotPath.getParent());
            page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath).setFullPage(true));
            logger.info("Saved screenshot for failed test to {}", screenshotPath.toAbsolutePath());
            try (FileInputStream screenshotStream = new FileInputStream(screenshotPath.toFile())) {
                Allure.addAttachment("Failure screenshot", "image/png", screenshotStream, "png");
                logger.info("Attached screenshot to Allure: {}", screenshotPath.toAbsolutePath());
            } catch (IOException e) {
                logger.warn("Failed to attach screenshot to Allure for {}.{}", testClass, testMethod, e);
            }
        } catch (NullPointerException e) {
            logger.warn("Screenshot capture skipped because the Playwright page is already closed for {}.{}", testClass, testMethod, e);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot for failed test {}.{}", testClass, testMethod, e);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logger.info("Test skipped: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // No-op
    }

    @Override
    public void onStart(ITestContext context) {
        logger.info("Test context started: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        logger.info("Test context finished: {}", context.getName());
    }
}
