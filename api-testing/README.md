# OrangeHRM API Testing — Task 3 (Bonus)

![Java](https://img.shields.io/badge/Java-11-orange?logo=java)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.4.0-green)
![TestNG](https://img.shields.io/badge/TestNG-7.9.0-red)
![Maven](https://img.shields.io/badge/Maven-Build-blue?logo=apachemaven)

Automated API test suite for the [OrangeHRM](https://opensource-demo.orangehrmlive.com/) recruitment module, built with **REST Assured** and **TestNG**. Covers full CRUD lifecycle for candidates: create → read → delete → verify deletion.

---

## 📁 Project Structure

```
OrangeHRM_API_Testing/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com.orangehrm/
│   └── test/
│       └── java/
│           └── com.orangehrm/
│               ├── base/
│               │   └── BaseTest.java        # Auth flow (CSRF + session cookie)
│               ├── config/
│               │   └── ApiConfig.java       # Base URL, endpoints, credentials
│               └── tests/
│                   ├── AuthTest.java        # Session smoke test
│                   └── CandidateApiTest.java # CRUD tests for candidates
├── pom.xml
└── testng.xml
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 11+ |
| Apache Maven | 3.6+ |
| Internet access | Required (hits live demo site) |

---

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/your-username/OrangeHRM_API_Testing.git
cd OrangeHRM_API_Testing
```

### 2. Install dependencies

```bash
mvn clean install -DskipTests
```

### 3. Run the tests

```bash
mvn test
```

---

## 🔐 Authentication Flow

The `BaseTest` class runs a **3-step auth flow** once before the entire suite via `@BeforeSuite`:

```
GET  /auth/login      →  Extract CSRF token + initial session cookie
POST /auth/validate   →  Submit credentials → receive authenticated session cookie (302)
GET  /api/v2/...      →  Validate session is active (expect non-401)
```

The resulting `sessionCookie` and `csrfToken` are shared as `protected static` fields with all subclasses.

---

## 🧪 Test Cases

### `AuthTest` — Session Smoke Test

| # | Test | Method | Expected |
|---|------|--------|----------|
| 1 | Verify session is active | `GET /api/v2/recruitment/candidates?limit=1&offset=0` | `200 OK` |

### `CandidateApiTest` — CRUD Lifecycle

| Priority | Test | Method | Endpoint | Expected |
|----------|------|--------|----------|----------|
| 1 | Create candidate | `POST` | `/api/v2/recruitment/candidates` | `200` + valid ID + correct firstName |
| 2 | Get candidate by ID | `GET` | `/api/v2/recruitment/candidates/{id}` | `200` + firstName == "Ahmed" |
| 3 | Delete candidate | `DELETE` | `/api/v2/recruitment/candidates` | `200 OK` |
| 4 | Verify deletion | `GET` | `/api/v2/recruitment/candidates/{id}` | `404 Not Found` |

> Tests 2, 3, and 4 use `dependsOnMethods` to chain from `createCandidate`. If creation fails, dependent tests are skipped automatically.

---

## 🔧 Configuration

All settings live in `ApiConfig.java`:

```java
public static final String BASE_URL      = "https://opensource-demo.orangehrmlive.com";
public static final String LOGIN_PAGE    = "/web/index.php/auth/login";
public static final String LOGIN_SUBMIT  = "/web/index.php/auth/validate";
public static final String CANDIDATES   = "/web/index.php/api/v2/recruitment/candidates";
public static final String USERNAME     = "Admin";
public static final String PASSWORD     = "admin123";
```

> ⚠️ **For CI/CD environments**, move `USERNAME` and `PASSWORD` to environment variables or a `.properties` file and load them at runtime. Never commit credentials to source control.

---

## 📦 Dependencies

```xml
<!-- REST Assured -->
io.rest-assured : rest-assured : 5.4.0

<!-- TestNG -->
org.testng : testng : 7.9.0

<!-- JSON -->
org.json : json : 20240303

<!-- Jackson -->
com.fasterxml.jackson.core : jackson-databind : 2.17.0
```

---

## 🗂️ Test Suite (testng.xml)

```xml
<suite name="OrangeHRM API Test Suite">
  <test name="Authentication Tests">
    <class name="com.orangehrm.tests.AuthTest"/>
  </test>
  <test name="Recruitment API Tests">
    <class name="com.orangehrm.tests.CandidateApiTest"/>
  </test>
</suite>
```

> **Note:** Make sure class names include the full package path `com.orangehrm.tests.*` to avoid `ClassNotFoundException`.

---

## 📊 Sample Test Output

```
[Auth]      GET  /auth/login          → 200 OK  | CSRF extracted
[Auth]      POST /auth/validate       → 302 Redirect | Session established
[Auth]      GET  /candidates?limit=1  → 200 OK  | Session validated

[AuthTest]           verifySessionIsActive   → PASSED ✅
[CandidateApiTest]   createCandidate         → PASSED ✅  (id=142)
[CandidateApiTest]   getCandidate            → PASSED ✅
[CandidateApiTest]   deleteCandidate         → PASSED ✅
[CandidateApiTest]   verifyDeletion          → PASSED ✅
```

---

## 🛠️ Troubleshooting

| Problem | Cause | Fix |
|---------|-------|-----|
| `CSRF token not found` | Login page HTML changed | Update regex in `BaseTest.authenticate()` |
| `Login failed — expected 302` | Wrong credentials or site down | Check `ApiConfig` credentials |
| `Session validation failed (401)` | Cookie not persisted correctly | Inspect `Set-Cookie` header in login response |
| `ClassNotFoundException` in TestNG | Wrong package in `testng.xml` | Use full path: `com.orangehrm.tests.ClassName` |
| Tests skipped after `createCandidate` fails | `dependsOnMethods` triggered | Fix create test first; others depend on it |

---

## 🌐 Target Application

| Field | Value |
|-------|-------|
| App | OrangeHRM (Open Source Demo) |
| Base URL | `https://opensource-demo.orangehrmlive.com` |
| Module | Recruitment → Candidates |
| API Version | v2 |
| Auth Type | Session cookie + CSRF token |

---

## 📝 Notes

- The demo site resets periodically — tests are designed to be fully self-contained (create their own data and clean up after themselves).
- `useRelaxedHTTPSValidation()` is enabled in REST Assured to handle the demo site's SSL certificate.
- Each candidate is created with a **unique email** using `System.currentTimeMillis()` to avoid conflicts across runs.

---

## 👤 Author

Built as part of **Task 3 – Bonus API Testing** using REST Assured (Java) + TestNG.
