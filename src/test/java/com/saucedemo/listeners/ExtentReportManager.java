package com.saucedemo.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

public class ExtentReportManager implements ITestListener, ISuiteListener {

    private static final Logger logger = LogManager.getLogger(ExtentReportManager.class);
    private static final ExtentReports extent = new ExtentReports();
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();
    private static final String REPORT_DIR = "test-output/extent-reports";
    private static final String REPORT_FILE = "index.html";

    @Override
    public void onStart(ISuite suite) {
        logger.info("Initializing ExtentReports for suite: {}", suite.getName());
        try {
            Path reportPath = Paths.get(REPORT_DIR, REPORT_FILE);
            File reportFile = reportPath.toFile();
            reportFile.getParentFile().mkdirs();
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFile);
            sparkReporter.config().setDocumentTitle("SauceDemo Test Report");
            extent.attachReporter(sparkReporter);
            logger.info("ExtentReports initialized at {}", reportFile.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Failed to initialize ExtentReports", e);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        logger.info("Flushing ExtentReports for suite: {}", suite.getName());
        extent.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        logger.info("Starting test: {} - {}", testName, description);
        ExtentTest test = extent.createTest(testName, description == null ? "" : description);
        extentTestThreadLocal.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getExtentTest().log(Status.PASS, "Test passed");
        logger.info("Test passed: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = getExtentTest();
        String message = result.getThrowable() == null ? "Test failed" : result.getThrowable().getMessage();
        test.log(Status.FAIL, message);
        logger.error("Test failed: {} - {}", result.getMethod().getMethodName(), message, result.getThrowable());

        Path screenshotDir = Paths.get("test-output", "screenshots", result.getTestClass().getName());
        if (Files.exists(screenshotDir) && Files.isDirectory(screenshotDir)) {
            try {
                File latestScreenshot = Files.list(screenshotDir)
                        .filter(path -> path.getFileName().toString().startsWith(result.getMethod().getMethodName() + "_"))
                        .map(Path::toFile)
                        .filter(File::isFile)
                        .max(Comparator.comparingLong(File::lastModified))
                        .orElse(null);

                if (latestScreenshot != null) {
                    test.addScreenCaptureFromPath(latestScreenshot.getAbsolutePath());
                    logger.info("Embedded screenshot in report: {}", latestScreenshot.getAbsolutePath());
                } else {
                    logger.warn("No screenshot found for failed test: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
                }
            } catch (Exception e) {
                logger.warn("Unable to attach screenshot for test {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName(), e);
            }
        } else {
            logger.warn("Screenshot directory does not exist: {}", screenshotDir);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getExtentTest().log(Status.SKIP, "Test skipped");
        logger.info("Test skipped: {}", result.getMethod().getMethodName());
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

    private ExtentTest getExtentTest() {
        ExtentTest test = extentTestThreadLocal.get();
        if (test == null) {
            test = extent.createTest("Unknown Test");
            extentTestThreadLocal.set(test);
        }
        return test;
    }
}
