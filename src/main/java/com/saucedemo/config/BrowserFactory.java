package com.saucedemo.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public final class BrowserFactory {
    private static final ThreadLocal<Playwright> playwrightThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Browser> browserThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> contextThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();

    private BrowserFactory() {
        // utility class
    }

    public static Browser createBrowser(String browserName, boolean headless) {
        Playwright playwright = Playwright.create();
        playwrightThreadLocal.set(playwright);

        BrowserType browserType = switch (browserName.toLowerCase()) {
            case "chromium" -> playwright.chromium();
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser name: " + browserName + ". Supported values are chromium, firefox, webkit.");
        };

        Browser browser = browserType.launch(new BrowserType.LaunchOptions().setHeadless(headless));
        browserThreadLocal.set(browser);
        return browser;
    }

    public static Browser createBrowser() {
        ConfigReader config = ConfigReader.getInstance();
        String browserName = System.getProperty("browser", config.getBrowser());
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", String.valueOf(config.isHeadless())));
        return createBrowser(browserName, headless);
    }

    public static BrowserContext createContext(Browser browser) {
        if (browser == null) {
            throw new IllegalStateException("Browser must not be null when creating a BrowserContext.");
        }

        BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1280, 720)
                .setIgnoreHTTPSErrors(true)
                .setLocale("en-US"));
        contextThreadLocal.set(context);
        return context;
    }

    public static Page createPage(BrowserContext context) {
        if (context == null) {
            throw new IllegalStateException("BrowserContext must not be null when creating a Page.");
        }
        Page page = context.newPage();
        pageThreadLocal.set(page);
        return page;
    }

    public static Playwright getPlaywright() {
        return playwrightThreadLocal.get();
    }

    public static void closeAll() {
        Page page = pageThreadLocal.get();
        if (page != null) {
            try {
                page.close();
            } catch (Exception ignored) {
            }
            pageThreadLocal.remove();
        }

        BrowserContext context = contextThreadLocal.get();
        if (context != null) {
            try {
                context.close();
            } catch (Exception ignored) {
            }
            contextThreadLocal.remove();
        }

        Browser browser = browserThreadLocal.get();
        if (browser != null) {
            try {
                browser.close();
            } catch (Exception ignored) {
            }
            browserThreadLocal.remove();
        }

        Playwright playwright = playwrightThreadLocal.get();
        if (playwright != null) {
            try {
                playwright.close();
            } catch (Exception ignored) {
            }
            playwrightThreadLocal.remove();
        }
    }

    public static Browser getBrowser() {
        return browserThreadLocal.get();
    }

    public static BrowserContext getContext() {
        return contextThreadLocal.get();
    }

    public static Page getPage() {
        return pageThreadLocal.get();
    }
}
