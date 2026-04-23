package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ApiConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * Smoke test that confirms the shared session (established in {@link BaseTest})
 * is active and the Recruitment API is reachable before other suites run.
 */
public class AuthTest extends BaseTest {

    @Test(priority = 1)
    public void verifySessionIsActive() {
        Response response = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .when()
                .get(ApiConfig.CANDIDATES + "?limit=1&offset=0")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200,
                "Session is not active. Status: " + response.getStatusCode());
    }
}