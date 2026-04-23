package com.orangehrm.base;

import com.orangehrm.pages.AdminPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.DriverFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Abstract base for all TestNG test classes.
 * Manages the browser lifecycle and exposes shared Page Object references.
 */
public abstract class BaseTest {

    protected LoginPage loginPage;
    protected AdminPage adminPage;

    @Parameters("browser")
    @BeforeClass
    public void setUp(@Optional("chrome") String browser) {
        DriverFactory.initDriver(browser);
        loginPage = new LoginPage();
        adminPage = new AdminPage();
    }

    @AfterClass
    public void tearDown() {
        DriverFactory.quitDriver();
        System.out.println("[BaseTest] Browser closed.");
    }
}