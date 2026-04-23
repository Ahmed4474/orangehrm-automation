package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * End-to-end CRUD tests for the Recruitment Candidates API.
 * Tests are ordered and chained: create → read → delete → verify deletion.
 */
public class CandidateApiTest extends BaseTest {

    /** Shared across tests in this class; set by {@link #createCandidate()}. */
    private static int candidateId;

    /** Creates a new candidate and stores its ID for the remaining tests. */
    @Test(priority = 1)
    public void createCandidate() {
        long timestamp = System.currentTimeMillis();

        String body = "{\n" +
                "  \"firstName\": \"Ahmed\",\n" +
                "  \"middleName\": \"\",\n" +
                "  \"lastName\": \"Ali\",\n" +
                "  \"email\": \"ahmed.test" + timestamp + "@test.com\",\n" +
                "  \"contactNumber\": \"01012345678\",\n" +
                "  \"comment\": \"Added via REST Assured API Test\",\n" +
                "  \"consentToKeepData\": true\n" +
                "}";

        Response response = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post(ApiConfig.CANDIDATES)
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);

        candidateId = response.jsonPath().getInt("data.id");
        Assert.assertTrue(candidateId > 0, "Candidate ID must be a positive integer.");
        Assert.assertEquals(response.jsonPath().getString("data.firstName"), "Ahmed");
    }

    /** Retrieves the candidate by ID and verifies the stored data. */
    @Test(priority = 2, dependsOnMethods = "createCandidate")
    public void getCandidate() {
        Response response = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .when()
                .get(ApiConfig.CANDIDATES + "/" + candidateId)
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("data.firstName"), "Ahmed");
    }

    /** Deletes the candidate created in {@link #createCandidate()}. */
    @Test(priority = 3, dependsOnMethods = "createCandidate")
    public void deleteCandidate() {
        String body = "{\"ids\": [" + candidateId + "]}";

        Response response = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .delete(ApiConfig.CANDIDATES)
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
    }

    /** Confirms the deleted candidate is no longer accessible (expects 404). */
    @Test(priority = 4, dependsOnMethods = "deleteCandidate")
    public void verifyDeletion() {
        Response response = given()
                .cookie("orangehrm", sessionCookie)
                .header("X-XSRF-TOKEN", sessionCookie)
                .when()
                .get(ApiConfig.CANDIDATES + "/" + candidateId)
                .then()
                .log().status()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 404,
                "Candidate still accessible after deletion. Got: " + response.getStatusCode());
    }
}