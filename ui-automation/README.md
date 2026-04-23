# OrangeHRM Test Automation

End-to-end UI automation suite for the [OrangeHRM demo application](https://opensource-demo.orangehrmlive.com), built with Selenium WebDriver, TestNG, and Maven.

---

## Tech Stack

| Tool | Version |
|---|---|
| Java | 11 |
| Selenium WebDriver | 4.18.1 |
| TestNG | 7.9.0 |
| WebDriverManager | 5.7.0 |
| Maven | 3.x |

---

## Prerequisites

Make sure the following are installed on your machine:

- [Java JDK 11](https://adoptium.net/)
- [Maven](https://maven.apache.org/download.cgi)
- [Google Chrome](https://www.google.com/chrome/) (or Firefox / Edge)

Verify your setup:

```bash
java -version
mvn -version
```

---

## Project Structure

```
orangehrm-automation/
├── src/
│   ├── main/
│   │   ├── java/com/orangehrm/
│   │   │   ├── constants/    # AppConstants
│   │   │   ├── pages/        # BasePage, LoginPage, AdminPage
│   │   │   └── utils/        # DriverFactory, ConfigReader
│   │   └── resources/
│   │       └── config.properties
│   └── test/
│       └── java/com/orangehrm/
│           ├── base/         # BaseTest
│           └── tests/        # AdminUserTest
├── pom.xml
└── testng.xml
```

---

## Configuration

All environment settings are managed in `src/main/resources/config.properties`:

```properties
base.url=https://opensource-demo.orangehrmlive.com/
admin.username=Admin
admin.password=admin123
new.user.password=Admin@12345
browser=chrome
explicit.wait.seconds=25
employee.hint=a
```

To run on a different browser, change the `browser` value to `firefox` or `edge`.

---

## How to Run

### Run all tests

```bash
mvn test
```

### Run with a specific browser

```bash
mvn test -Dbrowser=firefox
```

### Run directly via TestNG XML

```bash
mvn test -DsuiteXmlFile=testng.xml
```

---

## Test Scenarios

| # | Test | Description |
|---|---|---|
| 1 | `loginTest` | Verifies admin login and Dashboard visibility |
| 2 | `navigateToAdminAndCaptureCount` | Navigates to user list and asserts at least one record exists |
| 3 | `addUserAndVerifyCountIncreased` | Creates a new user and asserts count increases by 1 |
| 4 | `searchAndDeleteUserAndVerifyCountDecreased` | Deletes the test user and asserts count decreases by 1 |

Tests run in order — if one fails, all subsequent tests are skipped automatically.

---

## Design Decisions

- **Page Object Model** — each screen has a dedicated class (`LoginPage`, `AdminPage`) that encapsulates all locators and actions, keeping tests clean and readable.
- **Explicit Waits** — all synchronisation uses `WebDriverWait` with `ExpectedConditions`. A targeted `Thread.sleep` is used only for the employee autocomplete field, which depends on a network request before suggestions appear.
- **FluentWait** — used for the autocomplete dropdown to poll every 500ms with a custom timeout, independent of the global wait.
- **ConfigReader** — externalises all environment config to `config.properties`, making the suite easy to reconfigure without touching test code.
- **WebDriverManager** — handles browser driver binaries automatically, no manual `chromedriver` setup needed.
- **Dynamic usernames** — test users are created with `auto_<timestamp>` to avoid conflicts across repeated runs.

---

## Notes

- Do not commit real credentials to source control — use environment variables or a secrets manager for production environments.
- The suite targets the OrangeHRM public demo — test data may be reset periodically by the demo provider.
