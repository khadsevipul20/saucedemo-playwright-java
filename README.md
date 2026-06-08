# SauceDemo Playwright Java Test Automation

A comprehensive test automation framework for SauceDemo using Playwright, TestNG, and Allure reporting.

## Prerequisites

- **Java 21+** (configured in `pom.xml`)
- **Maven 3.9+**
- **Git**

## Tech Stack

- **Playwright Java** - Browser automation
- **TestNG** - Test framework with parallel execution
- **Allure** - Interactive test reporting
- **ExtentReports** - HTML test reports with screenshots
- **Log4j2** - Logging framework
- **Maven** - Build and dependency management

## Why Java Playwright?

This suite uses Java Playwright because the repository already targets a Java automation ecosystem with strong existing test infrastructure. Using Java allows the same team to leverage enterprise-grade tooling, existing Java build pipelines, and strong static typing while still delivering a modern E2E test architecture equivalent to a TypeScript setup.

Java Playwright is effectively equivalent to a TypeScript test suite in capabilities, with:
- strong compile-time type safety
- first-class Playwright browser automation support
- easy integration with Maven, TestNG, and Java reporting
- compatibility with existing Java CI/CD and logging standards

## Selector Strategy

Selectors prioritize stable app-specific `data-test` attributes exposed by the Sauce Demo UI. Login and checkout fields do not have reliable accessible labels on the live site, so those page objects use `data-test` selectors:

| Page | Locators |
| --- | --- |
| `LoginPage` | `[data-test="username"]`, `[data-test="password"]`, `[data-test="login-button"]` |
| `CheckoutPage` | `[data-test="firstName"]`, `[data-test="lastName"]`, `[data-test="postalCode"]`, `[data-test="continue"]`, `[data-test="finish"]` |

Other pages (e.g. `InventoryPage`, `CartPage`) also use `data-test` attributes or stable CSS selectors where appropriate. Role-based locators (e.g. `getByRole`) are used only when the element exposes a reliable accessible name, such as the nav menu button.

## Project Structure

```
src/
├── main/java/com/saucedemo/
│   ├── config/          # Configuration classes (BrowserFactory, ConfigReader)
│   ├── pages/           # Page Object Model (LoginPage, InventoryPage, CartPage, CheckoutPage)
│   └── components/      # Reusable UI components (NavBarComponent)
│
└── test/java/com/saucedemo/
    ├── base/            # Base test class setup
    ├── tests/           # Test classes (auth, e2e)
    ├── listeners/       # TestNG listeners (ScreenshotListener, ExtentReportManager, AllureTestNg)
    └── dataproviders/   # Test data providers

src/test/resources/
├── config.properties    # Default test configuration
├── testdata/            # JSON test data (credentials.json)
└── testng-suites/       # TestNG suite XML files (smoke, regression, e2e)

test-output/             # Extent Reports (HTML) and failure screenshots
target/allure-results/   # Allure test results (auto-generated)
target/allure-report/    # Generated Allure interactive dashboard
```

## Installation

```bash
# Install dependencies
mvn clean install -DskipTests

# Install Playwright browsers (required before first test run)
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

> **Note:** Playwright downloads browser binaries on first run if they are not installed. Run the install command above to avoid timeouts during test setup.

## Configuration

Edit `src/test/resources/config.properties`:

```properties
base.url=https://www.saucedemo.com
browser=chromium          # chromium, firefox, or webkit
headless=false            # default in config.properties; overridden by Maven (see below)
```

Maven system properties passed via the command line or `pom.xml` take precedence over `config.properties` for runtime execution:

| Property | Default in `pom.xml` | Override example |
| --- | --- | --- |
| `browser` | `chromium` | `-Dbrowser=firefox` |
| `headless` | `true` | `-Dheadless=false` |
| `env` | `staging` | `-Denv=staging` |
| `threads` | `2` | `-Dthreads=4` |

## Running Tests

Use `mvn clean test` for a fresh build before running suites, especially after locator or page object changes.

### 1. Run All Tests (Regression Suite — default)

Runs the full regression suite configured in `pom.xml` (24 tests):

```bash
mvn clean test
```

### 2. Run E2E Tests Suite

Dedicated end-to-end workflow coverage (7 tests):

```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml
```

### 3. Run Smoke Tests Suite

Quick sanity check for critical login flows:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml
```

### 4. Run Regression Tests Suite

Explicitly run the full regression suite:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/regression.xml
```

### 5. Run with Custom Browser

```bash
# Firefox
mvn clean test -Dbrowser=firefox -Dheadless=true

# WebKit
mvn clean test -Dbrowser=webkit -Dheadless=true
```

### 6. Run with Visible Browser (Headed Mode)

```bash
mvn clean test -Dheadless=false
```

### 7. Run with Custom Thread Count (Parallel Execution)

```bash
mvn clean test -Dthreads=4
```

### 8. Run E2E Suite in Headless Mode (CI-friendly)

```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml -Dheadless=true
```

## Allure Report Generation & Viewing

### Generate Allure Report (After Running Tests)
```bash
mvn allure:report
```

Generated report location: `target/allure-report/`

### Serve Allure Report (RECOMMENDED)
This starts a local web server and opens the interactive Allure dashboard automatically:
```bash
mvn allure:serve
```

**What this command does:**
- Starts a local web server on `http://localhost:4040`
- Automatically opens the Allure dashboard in your browser
- Shows interactive test results with timelines, graphs, and detailed logs
- Displays test history and trends

### View Report Manually
If `mvn allure:serve` doesn't open automatically:
```bash
open target/allure-report/index.html
```

## Complete Workflow Examples

### Quick Test & Report Generation
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml && mvn allure:report
```

### Run Tests, Generate Report, and View in Browser
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml && mvn allure:report && mvn allure:serve
```

### Parallel Test Execution with Reporting
```bash
mvn clean test -Dthreads=4 && mvn allure:report && mvn allure:serve
```

### Regression Suite with Full Report
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/regression.xml && mvn allure:serve
```

### Run Dedicated E2E Workflow Suite
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml -Dheadless=true && mvn allure:report
```

## Test Suites

### Smoke Suite
- **Location**: `src/test/resources/testng-suites/smoke.xml`
- **Purpose**: Quick sanity checks for critical functionality
- **Execution**: Parallel (2 threads by default)
- **Tests**:
  - `LoginTest.testSuccessfulLogin`
  - `LoginTest.testLogout`

### Regression Suite
- **Location**: `src/test/resources/testng-suites/regression.xml`
- **Purpose**: Comprehensive test coverage
- **Execution**: Parallel (2 threads by default)
- **Tests**: All LoginTest, DataDrivenLoginTest, and E2E flow cases
- **Edge cases**:
  - empty cart checkout attempt
  - duplicate item addition prevention
  - session invalidation after logout
  - checkout form validation for invalid input

### E2E Suite
- **Location**: `src/test/resources/testng-suites/e2e.xml`
- **Purpose**: Dedicated end-to-end workflow coverage for product browsing, cart, and checkout
- **Execution**: Parallel (2 threads by default)
- **Tests**:
  - `ProductBrowsingTest`
  - `CartTest`
  - `CheckoutTest`
  - `CartEdgeCasesTest`

## Reports

### Allure Report Features
- **Test Results**: Real-time pass/fail status with detailed logs
- **Timeline**: Visual execution timeline showing test duration
- **Screenshots**: Failure screenshots attached automatically
- **Test History**: Track test trends over time
- **Interactive Dashboard**: Graphs, statistics, and filtering
- **Video Playback**: Recorded test execution (if configured)

### ExtentReports
- **Location**: `test-output/extent-reports/index.html`
- **Features**: HTML report with screenshots and detailed logs
- **Auto-generated**: Created during test execution

## Test Data

### Login Credentials (SauceDemo)
- **Username**: `standard_user`
- **Password**: `secret_sauce`

### Data-Driven Tests
- Test data location: `src/test/resources/testdata/credentials.json`
- Loaded via `@DataProvider` in `CredentialsDataProvider`

## Listeners

The framework includes three main listeners for comprehensive reporting:

### ScreenshotListener
- Captures full-page screenshots on test failure
- Stores in: `test-output/screenshots/`
- Automatically attaches to Allure reports

### ExtentReportManager
- Generates HTML test report
- Stores in: `test-output/extent-reports/`
- Includes screenshots and detailed test execution logs

### AllureTestNg
- Collects test execution data for Allure
- Writes JSON results to: `target/allure-results/`
- Generates interactive dashboard

## Debugging

### Enable Verbose Logging
```bash
mvn test -X
```

### Run with Error Stack Traces
```bash
mvn -e test
```

### View TestNG XML Results
```bash
cat target/surefire-reports/testng-results.xml
```

### Clear All Previous Results
```bash
mvn clean
rm -rf target/allure-results allure-results
```

## Troubleshooting

### Login Timeouts (`waiting for getByLabel("Username")` or similar)

The Sauce Demo UI exposes login and checkout fields via `data-test` attributes, not accessible labels. Ensure `LoginPage` and `CheckoutPage` use `data-test` selectors and rebuild before running:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml
```

### Playwright Browsers Not Installed

If tests fail during browser setup with download errors from `cdn.playwright.dev`:

```bash
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

### Allure Report Not Generating
```bash
# Verify result files exist
ls target/allure-results/

# If empty, re-run tests
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml

# Then generate report
mvn allure:report
```

### Tests Running Sequentially Instead of Parallel
1. Check `parallel="methods"` in suite XML files
2. Verify `thread-count="2"` is set
3. Check `allure.results.directory` system property in `pom.xml`

### Browser Not Launching
```bash
# Run with visible browser for local debugging
mvn clean test -Dheadless=false

# Reinstall Playwright browsers if missing
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

### SLF4J Logger Warning (Non-critical)
This warning does not affect test execution:
```
SLF4J: Failed to load class "org.slf4j.impl.StaticLoggerBinder"
```

## CI/CD Integration

### GitHub Actions
```yaml
- name: Run Tests with Allure Report
  run: |
    mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
    mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml -Dheadless=true
    mvn allure:report
```

### Jenkins Pipeline
```groovy
stage('Test') {
  steps {
    sh 'mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"'
    sh 'mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/regression.xml -Dheadless=true'
    sh 'mvn allure:report'
    publishHTML([
      reportDir: 'target/allure-report',
      reportFiles: 'index.html',
      reportName: 'Allure Report'
    ])
  }
}
```

## Maven Configuration

Key properties in `pom.xml`:
```xml
<maven.compiler.source>21</maven.compiler.source>
<maven.compiler.target>21</maven.compiler.target>
<playwright.version>1.59.0</playwright.version>
<testng.version>7.9.0</testng.version>
<allure.testng.version>2.25.0</allure.testng.version>
<allure.maven.version>3.0.1</allure.maven.version>
```

## Best Practices

1. **Use Page Object Model**: Keep page interactions in dedicated page classes
2. **Prefer `data-test` selectors**: Use stable app attributes for Sauce Demo form fields
3. **Use ThreadLocal for Thread Safety**: Prevents race conditions in parallel tests
4. **Always Capture Screenshots**: Automatically handled by ScreenshotListener on failures
5. **Use Data Providers**: For parameterized data-driven testing
6. **Write Meaningful Test Names**: Improves readability in Allure reports
7. **Run `mvn clean test` after locator changes**: Ensures compiled classes match source

## Folder Structure Reference

| Folder | Description |
| --- | --- |
| `src/main/java` | Application source code and framework helpers |
| `src/test/java` | Test classes, data providers, listeners, and base test setup |
| `src/test/resources` | Test resources, configuration files, and TestNG suites |
| `target/` | Maven build output and generated Allure reports |
| `test-output/` | ExtentReports HTML output and screenshots |
| `target/allure-results/` | Allure test result JSON files |

## Submission Notes

- The challenge requested a Claude Code conversation log as part of the submission.
- A dedicated Claude Code subscription was not available for this project, so the work was completed using the current AI-assisted session in this environment.

## Documentation & Resources

- [Playwright Java Documentation](https://playwright.dev/java/)
- [TestNG Official Documentation](https://testng.org/)
- [Allure Report Documentation](https://docs.qameta.io/allure/)
- [SauceDemo Application](https://www.saucedemo.com)
- [Maven Documentation](https://maven.apache.org/guides/)

## License

This project is for educational and testing purposes.
