# 🧪 OrangeHRM Test Automation Suite

> **iGenTech QC Assessment** — Full test automation solution covering UI and API testing for the [OrangeHRM Demo Application](https://opensource-demo.orangehrmlive.com/).

---

## 📁 Repository Structure

```
orangehrm-automation/
│
├── README.md                  ← You are here (top-level overview)
│
├── ui-automation/             ← Task 2: Selenium + TestNG UI Automation
│   ├── src/
│   │   ├── main/java/com/orangehrm/
│   │   │   ├── constants/     # AppConstants
│   │   │   ├── pages/         # BasePage, LoginPage, AdminPage (POM)
│   │   │   └── utils/         # DriverFactory, ConfigReader
│   │   └── resources/
│   │       └── config.properties
│   └── test/java/com/orangehrm/
│       ├── base/              # BaseTest
│       └── tests/             # AdminUserTest
│   ├── pom.xml
│   ├── testng.xml
│   └── README.md              ← UI-specific setup & run instructions
│
└── api-testing/               ← Task 3 (Bonus): REST Assured API Automation
    ├── src/test/java/com/orangehrm/
    │   ├── base/              # BaseTest (Auth flow)
    │   ├── config/            # ApiConfig
    │   └── tests/             # AuthTest, CandidateApiTest
    ├── pom.xml
    ├── testng.xml
    └── README.md              ← API-specific setup & run instructions
```

---

## 🗂️ What's Covered

| Task | Type | Framework | Status |
|------|------|-----------|--------|
| Task 1 | Manual Testing — SauceDemo | Excel (22 TCs + 10 Bugs) | ✅ Delivered via Google Drive |
| Task 2 | UI Automation — OrangeHRM | Selenium WebDriver + TestNG + POM | ✅ |
| Task 3 | API Automation (Bonus) — OrangeHRM | REST Assured + TestNG | ✅ |

---

## ⚡ Quick Start

### Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 11+ |
| Apache Maven | 3.6+ |
| Google Chrome | Latest |
| Internet access | Required |

### Run UI Automation Tests

```bash
cd ui-automation
mvn test
```

### Run API Automation Tests

```bash
cd api-testing
mvn test
```

For full setup details (browser options, config overrides, troubleshooting), see the `README.md` inside each subfolder.

---

## 🎯 Test Scenarios at a Glance

### UI Automation — `ui-automation/`

End-to-end flow on the Admin → User Management screen:

| # | Test | Assertion |
|---|------|-----------|
| 1 | Login as Admin | Dashboard is visible |
| 2 | Navigate to Admin tab | At least 1 record exists |
| 3 | Add a new user | Record count increases by 1 |
| 4 | Search → Delete user | Record count decreases by 1 |

### API Automation — `api-testing/`

Full CRUD lifecycle for the Recruitment Candidates endpoint:

| # | Test | Method | Expected |
|---|------|--------|----------|
| 1 | Session smoke test | GET /candidates | 200 OK |
| 2 | Create candidate | POST /candidates | 200 + valid ID |
| 3 | Get candidate by ID | GET /candidates/{id} | 200 + correct data |
| 4 | Delete candidate | DELETE /candidates | 200 OK |
| 5 | Verify deletion | GET /candidates/{id} | 404 Not Found |

---

## 🏗️ Design Highlights

- **Page Object Model (POM)** — locators and actions are fully encapsulated per screen; tests contain zero selector logic
- **Explicit Waits everywhere** — `WebDriverWait` + `ExpectedConditions` for all UI synchronisation; `Thread.sleep` used only once for an autocomplete network call, with a documented comment explaining why
- **Externalised configuration** — all URLs, credentials, timeouts, and browser choice live in `config.properties`; nothing is hardcoded in test classes
- **Thread-safe WebDriver** — `DriverFactory` uses `ThreadLocal<WebDriver>` for safe parallel execution
- **Auto driver management** — WebDriverManager handles chromedriver/geckodriver binaries; no manual setup needed
- **Dynamic test data** — usernames and emails use `System.currentTimeMillis()` as suffix to avoid conflicts across repeated runs
- **3-step API auth** — `BaseTest` extracts CSRF token from the login page HTML, authenticates, and validates the session before any test runs
- **Self-cleaning tests** — API tests create their own candidate and delete it; UI tests create and delete the user within the same run

---

## 📝 Notes

- The OrangeHRM demo resets periodically — tests are fully self-contained and leave no residual data
- Do not commit real credentials to source control; move them to environment variables for CI/CD pipelines
- `useRelaxedHTTPSValidation()` is enabled in REST Assured to handle the demo site's self-signed certificate

---

## 👤 Author

**Ahmed Wageh** — iGenTech QC Assessment Submission
