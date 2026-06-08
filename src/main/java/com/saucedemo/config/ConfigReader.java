package com.saucedemo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {
    private static final String CONFIG_FILE = "/config.properties";
    private static ConfigReader instance;
    private final Properties properties;

    private ConfigReader() {
        properties = new Properties();
        try (InputStream input = getClass().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Unable to locate config.properties on the classpath.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties file.", e);
        }
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public String getBaseUrl() {
        return getRequiredProperty("base.url");
    }

    public String getBrowser() {
        return getRequiredProperty("browser");
    }

    public boolean isHeadless() {
        return Boolean.parseBoolean(getRequiredProperty("headless"));
    }

    public int getImplicitWait() {
        return getIntProperty("implicit.wait");
    }

    public int getExplicitWait() {
        return getIntProperty("explicit.wait");
    }

    public String getScreenshotDir() {
        return getRequiredProperty("screenshot.dir");
    }

    public String getReportDir() {
        return getRequiredProperty("report.dir");
    }

    public String getStandardUser() {
        return getRequiredProperty("standard.user");
    }

    public String getLockedUser() {
        return getRequiredProperty("locked.user");
    }

    public String getProblemUser() {
        return getRequiredProperty("problem.user");
    }

    public String getPerformanceUser() {
        return getRequiredProperty("performance.user");
    }

    public String getPassword() {
        return getRequiredProperty("password");
    }

    private String getRequiredProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required property '" + key + "' is missing or empty in config.properties.");
        }
        return value.trim();
    }

    private int getIntProperty(String key) {
        String value = getRequiredProperty(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Property '" + key + "' must be a valid integer in config.properties.", e);
        }
    }
}
