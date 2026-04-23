package com.orangehrm.base;

import com.orangehrm.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.BeforeSuite;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Base class for all test suites.
 * Runs a full authentication flow once before the suite starts and exposes
 * the resulting session cookie and CSRF token to every subclass.
 */
public class BaseTest {

    protected static String sessionCookie = "";
    protected static String csrfToken     = "";

    @BeforeSuite
    public void setup() {
        RestAssured.baseURI = ApiConfig.BASE_URL;
        RestAssured.useRelaxedHTTPSValidation();
        authenticate();
    }

    /**
     * Three-step authentication flow:
     * <ol>
     *   <li>GET login page → extract CSRF token and initial session cookie.</li>
     *   <li>POST credentials → capture the authenticated session cookie.</li>
     *   <li>GET a protected endpoint → verify the session is usable.</li>
     * </ol>
     *
     * @throws RuntimeException if any step fails, halting the entire suite.
     */
    private void authenticate() {

        // Step 1 — fetch the login page to obtain CSRF token and initial cookie
        Response loginPage = given()
                .when()
                .get(ApiConfig.LOGIN_PAGE)
                .then()
                .extract().response();

        String html          = loginPage.getBody().asString();
        String initialCookie = loginPage.getCookie("orangehrm");

        Matcher matcher = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"").matcher(html);
        if (matcher.find()) {
            csrfToken = matcher.group(1);
        } else {
            throw new RuntimeException("CSRF token not found in login page HTML.");
        }

        // Step 2 — submit credentials; a 302 redirect indicates successful login
        Response loginResponse = given()
                .cookie("orangehrm", initialCookie)
                .contentType(ContentType.URLENC)
                .formParam("_token",   csrfToken)
                .formParam("username", ApiConfig.USERNAME)
                .formParam("password", ApiConfig.PASSWORD)
                .redirects().follow(false)
                .when()
                .post(ApiConfig.LOGIN_SUBMIT)
                .then()
                .log().status()
                .extract().response();

        if (loginResponse.getStatusCode() != 302) {
            throw new RuntimeException(
                    "Login failed — expected 302 but got: " + loginResponse.getStatusCode());
        }

        String newCookie = loginResponse.getCookie("orangehrm");
        sessionCookie    = (newCookie != null && !newCookie.isEmpty()) ? newCookie : initialCookie;

        // Step 3 — validate session against a known protected endpoint
        int checkStatus = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .when()
                .get(ApiConfig.CANDIDATES + "?limit=1&offset=0")
                .then()
                .log().status()
                .extract().response()
                .getStatusCode();

        if (checkStatus == 401) {
            throw new RuntimeException("Session validation failed (401). Stopping suite.");
        }
    }
}