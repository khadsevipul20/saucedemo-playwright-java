package com.saucedemo.dataproviders;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Objects;

public final class CredentialsDataProvider {

    private static final Logger logger = LogManager.getLogger(CredentialsDataProvider.class);
    private static final String CREDENTIALS_FILE = "/testdata/credentials.json";
    private static final Credential[] CREDENTIALS = loadCredentials();

    private CredentialsDataProvider() {
        // utility class
    }

    @DataProvider(name = "loginCredentials")
    public static Object[][] loginCredentials() {
        return Arrays.stream(CREDENTIALS)
                .map(credential -> new Object[]{credential.username, credential.password, credential.expectedResult, credential.description})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "validCredentials")
    public static Object[][] validCredentials() {
        return Arrays.stream(CREDENTIALS)
                .filter(credential -> "success".equalsIgnoreCase(credential.expectedResult))
                .map(credential -> new Object[]{credential.username, credential.password, credential.expectedResult, credential.description})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "invalidCredentials")
    public static Object[][] invalidCredentials() {
        return Arrays.stream(CREDENTIALS)
                .filter(credential -> "invalid".equalsIgnoreCase(credential.expectedResult)
                        || "locked".equalsIgnoreCase(credential.expectedResult))
                .map(credential -> new Object[]{credential.username, credential.password, credential.expectedResult, credential.description})
                .toArray(Object[][]::new);
    }

    private static Credential[] loadCredentials() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream input = CredentialsDataProvider.class.getResourceAsStream(CREDENTIALS_FILE)) {
            if (input == null) {
                throw new RuntimeException("Unable to locate credentials file on the classpath: " + CREDENTIALS_FILE);
            }
            Credential[] credentials = mapper.readValue(input, Credential[].class);
            logger.info("Loaded {} credentials from {}", credentials.length, CREDENTIALS_FILE);
            return credentials;
        } catch (IOException e) {
            throw new RuntimeException("Unable to read credentials from " + CREDENTIALS_FILE, e);
        }
    }

    public static final class Credential {
        public final String username;
        public final String password;
        public final String expectedResult;
        public final String description;

        @JsonCreator
        public Credential(
                @JsonProperty("username") String username,
                @JsonProperty("password") String password,
                @JsonProperty("expectedResult") String expectedResult,
                @JsonProperty("description") String description) {
            this.username = Objects.requireNonNullElse(username, "");
            this.password = Objects.requireNonNullElse(password, "");
            this.expectedResult = Objects.requireNonNullElse(expectedResult, "");
            this.description = Objects.requireNonNullElse(description, "");
        }
    }
}
