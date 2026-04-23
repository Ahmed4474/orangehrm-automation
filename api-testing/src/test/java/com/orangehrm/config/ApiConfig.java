package com.orangehrm.config;

/**
 * Central configuration for API base URL, endpoint paths, and credentials.
 * Move sensitive values (username/password) to environment variables or a
 * properties file before deploying to CI/CD.
 */
public final class ApiConfig {

    private ApiConfig() {}

    // ── Base ──────────────────────────────────────────────────────────────────
    public static final String BASE_URL = "https://opensource-demo.orangehrmlive.com";

    // ── Auth endpoints ────────────────────────────────────────────────────────
    public static final String LOGIN_PAGE   = "/web/index.php/auth/login";
    public static final String LOGIN_SUBMIT = "/web/index.php/auth/validate";

    // ── Recruitment endpoints ─────────────────────────────────────────────────
    public static final String CANDIDATES = "/web/index.php/api/v2/recruitment/candidates";

    // ── Credentials ───────────────────────────────────────────────────────────
    public static final String USERNAME = "Admin";
    public static final String PASSWORD = "admin123";
}