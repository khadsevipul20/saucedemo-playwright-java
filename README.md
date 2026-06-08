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

Selectors use user-visible locators where possible while retaining stability for this application. For example, login inputs now use `page.getByLabel("Username")` and `page.getByLabel("Password")`, and the login button uses `page.getByRole(AriaRole.BUTTON, ...)`. When a stable app-specific attribute is needed, the suite still uses the most resilient selector available.

## Project Structure

```
src/
├── main/java/com/saucedemo/
│   ├── config/          # Configuration classes (BrowserFactory, ConfigReader)
│   ├── pages/           # Page Object Model (LoginPage, InventoryPage)
│   ├── components/      # Reusable UI components (NavBarComponent)
│   └── utils/           # Utility functions
│
└── test/java/com/saucedemo/
    ├── base/            # Base test class setup
    ├── tests/           # Test classes (LoginTest, DataDrivenLoginTest)
    ├── listeners/       # TestNG listeners (ScreenshotListener, ExtentReportManager, AllureTestNg)
    └── dataproviders/   # Test data providers

test-output/            # Extent Reports (HTML)
allure-results/         # Allure test results (auto-generated)
target/allure-report/   # Generated Allure interactive dashboard
```

## Installation

```bash
# Install dependencies and Playwright browsers
mvn clean install
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps"
```

## Configuration

### Browser Configuration

Edit `src/test/resources/config.properties`:
```properties
base.url=https://www.saucedemo.com
browser=chromium          # chromium, firefox, or webkit
headless=true             # true or false for headless mode
env=staging               # staging or production
threads=2                 # number of parallel threads
```

## Running Tests

### 1. Run All Tests
```bash
mvn test
```

### 2. Run Smoke Tests Suite (Quick Sanity Check)
```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml
```

### 3. Run Regression Tests Suite (Comprehensive Coverage)
```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/regression.xml
```

### 4. Run with Custom Browser
```bash
# Firefox
mvn test -Dbrowser=firefox -Dheadless=true

# WebKit
mvn test -Dbrowser=webkit -Dheadless=true
```

### 5. Run with Visible Browser (Headed Mode)
```bash
mvn test -Dheadless=false
```

### 6. Run with Custom Thread Count (Parallel Execution)
```bash
# Run with 4 parallel threads
mvn test -Dthreads=4
```

### 7. Clean Build and Run Tests
```bash
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml
```

### 8. Run E2E Tests Suite (Workflow Coverage)
```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml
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
# Run smoke tests and generate report
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml && mvn allure:report
```

### Run Tests, Generate Report, and View in Browser
```bash
# One-command workflow: test → generate → serve
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml && mvn allure:report && mvn allure:serve
```

### Parallel Test Execution with Reporting
```bash
# Run tests with 4 parallel threads, generate report, and serve
mvn clean test -Dthreads=4 && mvn allure:report && mvn allure:serve
```

### Regression Suite with Full Report
```bash
# Run comprehensive regression tests and generate detailed report
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/regression.xml && mvn allure:serve
```

### Run Dedicated E2E Workflow Suite
```bash
# Run full end-to-end workflow coverage and generate report
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/e2e.xml && mvn allure:report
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
- Test data location: `src/test/resources/testdata/`
- Loaded via `@DataProvider` annotations in test classes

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
# Verify browser configuration in config.properties
# Try with visible browser
mvn test -Dheadless=false

# Reinstall Playwright browsers if missing
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps"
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
    mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml
    mvn allure:report
```

### Jenkins Pipeline
```groovy
stage('Test') {
  steps {
    sh 'mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/smoke.xml'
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
2. **Use ThreadLocal for Thread Safety**: Prevents race conditions in parallel tests
3. **Always Capture Screenshots**: Automatically handled by ScreenshotListener on failures
4. **Use Data Providers**: For parameterized data-driven testing
5. **Write Meaningful Test Names**: Improves readability in Allure reports
6. **Review Allure Reports**: Analyze test trends and patterns after runs

## Folder Structure Reference

| Folder | Description |
| --- | --- |
| `src/main/java` | Application source code and framework helpers |
| `src/test/java` | Test classes, data providers, listeners, and base test setup |
| `src/test/resources` | Test resources, configuration files, and TestNG suites |
| `target/` | Maven build output and generated Allure reports |
| `test-output/` | ExtentReports HTML output and screenshots |
| `allure-results/` | Allure test result JSON files |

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
