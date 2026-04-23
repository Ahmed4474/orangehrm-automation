package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object for the OrangeHRM login screen. */
public class LoginPage extends BasePage {

    private final By usernameField   = By.name("username");
    private final By passwordField   = By.name("password");
    private final By loginButton     = By.cssSelector("button[type='submit']");
    private final By dashboardHeader = By.xpath("//h6[text()='Dashboard']");

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).clear();
        driver.findElement(usernameField).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(loginButton).click();
    }

    public boolean isDashboardDisplayed() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(dashboardHeader)
            ).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}