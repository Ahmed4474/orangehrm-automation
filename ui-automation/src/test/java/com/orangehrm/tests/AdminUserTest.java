package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * End-to-end tests for Admin → User Management.
 * Each test depends on the previous one; a failure causes subsequent tests to be skipped.
 */
public class AdminUserTest extends BaseTest {

    private static final String NEW_USERNAME = "auto_" + System.currentTimeMillis();

    @Test(priority = 1)
    public void loginTest() {
        loginPage.navigateTo(AppConstants.BASE_URL);
        loginPage.login(AppConstants.ADMIN_USERNAME, AppConstants.ADMIN_PASSWORD);
        Assert.assertTrue(loginPage.isDashboardDisplayed(),
                "Login failed — Dashboard not visible.");
        System.out.println("[Test] Login successful");
    }

    @Test(priority = 2, dependsOnMethods = "loginTest")
    public void navigateToAdminAndCaptureCount() {
        adminPage.clickAdminMenu();
        int count = adminPage.getRecordsCount();
        Assert.assertTrue(count > 0, "Expected at least one user record.");
        System.out.println("[Test] Initial count: " + count);
    }

    @Test(priority = 3, dependsOnMethods = "navigateToAdminAndCaptureCount")
    public void addUserAndVerifyCountIncreased() {
        int before = adminPage.getRecordsCount();
        adminPage.clickAdd();
        adminPage.fillUserForm(AppConstants.EMPLOYEE_HINT, NEW_USERNAME, AppConstants.NEW_USER_PASSWORD);
        adminPage.clickSave();
        adminPage.clickAdminMenu();
        int after = adminPage.getRecordsCount();
        Assert.assertEquals(after, before + 1, "Count should increase by 1 after add.");
        System.out.println("[Test] User added: " + before + " -> " + after);
    }

    @Test(priority = 4, dependsOnMethods = "addUserAndVerifyCountIncreased")
    public void searchAndDeleteUserAndVerifyCountDecreased() {
        int before = adminPage.getRecordsCount();
        adminPage.searchByUsername(NEW_USERNAME);
        adminPage.deleteSearchedUser(NEW_USERNAME);
        adminPage.resetSearch();
        int after = adminPage.getRecordsCount();
        Assert.assertEquals(after, before - 1, "Count should decrease by 1 after delete.");
        System.out.println("[Test] User deleted: " + before + " -> " + after);
    }
}