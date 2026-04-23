package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;

/** Page Object for the Admin → User Management screen. */
public class AdminPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────

    private final By adminMenuLink        = By.xpath("//span[text()='Admin']");
    private final By recordsCountText     = By.xpath(
            "/html/body/div/div[1]/div[2]/div[2]/div/div[2]/div[2]/div/span");
    private final By addButton            = By.xpath("//button[normalize-space()='Add']");
    private final By userRoleDropdown     = By.xpath("//form//div[1]/div/div[1]/div/div[2]");
    private final By statusDropdown       = By.xpath("//form//div[1]/div/div[3]/div/div[2]");
    private final By employeeNameField    = By.xpath("//input[@placeholder='Type for hints...']");
    private final By autoCompleteDropdown = By.xpath(
            "//div[contains(@class,'oxd-autocomplete-dropdown')]");
    private final By firstAutoOption      = By.xpath(
            "//div[contains(@class,'oxd-autocomplete-dropdown')]//div[@role='option'][1]");
    private final By usernameInputAdd     = By.xpath(
            "/html/body/div/div[1]/div[2]/div[2]/div/div/form/div[1]/div/div[4]/div/div[2]/input");
    private final By passwordInput        = By.xpath("(//input[@type='password'])[1]");
    private final By confirmPasswordInput = By.xpath("(//input[@type='password'])[2]");
    private final By saveButton           = By.xpath("//button[normalize-space()='Save']");
    private final By searchUsernameInput  = By.xpath(
            "(//input[@class='oxd-input oxd-input--active'])[1]");
    private final By searchButton         = By.xpath("//button[normalize-space()='Search']");
    private final By confirmDeleteButton  = By.xpath("//button[normalize-space()='Yes, Delete']");
    private final By tableBody            = By.xpath("//div[@class='oxd-table-body']");
    private final By tableRow             = By.xpath(
            "//div[@class='oxd-table-body']" +
                    "//div[@class='oxd-table-row oxd-table-row--with-border']");
    private final By resetButton          = By.xpath("//button[normalize-space()='Reset']");

    // ── Helpers ───────────────────────────────────────────────────────────────

    private By dropdownOption(String text) {
        return By.xpath(
                "//div[contains(@class,'oxd-select-dropdown')]//span[text()='" + text + "']");
    }

    private By deleteButtonForUser(String username) {
        return By.xpath(
                "//div[@class='oxd-table-body']" +
                        "//div[@class='oxd-table-row oxd-table-row--with-border']" +
                        "[.//*[contains(text(),'" + username + "')]]" +
                        "//button[contains(@class,'oxd-icon-button')]");
    }

    /**
     * Polls every 500 ms up to {@code timeoutSeconds} for a condition.
     * Used for dynamic elements that need a custom timeout window.
     */
    private FluentWait<WebDriver> fluentWait(int timeoutSeconds) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void clickAdminMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(adminMenuLink)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(tableBody));
        wait.until(ExpectedConditions.visibilityOfElementLocated(recordsCountText));
    }

    public int getRecordsCount() {
        WebElement el = wait.until(
                ExpectedConditions.visibilityOfElementLocated(recordsCountText));
        System.out.println("[AdminPage] Records text: " + el.getText());
        return Integer.parseInt(el.getText().replaceAll("[^0-9]", ""));
    }

    public void clickAdd() {
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
    }


    /**
     * Fills the Add User form.
     *
     * A brief pause after typing the employee hint allows the server to return
     * autocomplete suggestions before the explicit wait begins polling.
     * Only after a suggestion is selected does the method proceed to fill
     * the remaining fields, ensuring correct form state throughout.
     */
    public void fillUserForm(String employeeHint, String username, String password) {

        // 1. User Role
        wait.until(ExpectedConditions.elementToBeClickable(userRoleDropdown)).click();
        wait.until(ExpectedConditions.elementToBeClickable(dropdownOption("ESS"))).click();

        // 2. Employee Name
        WebElement empField = wait.until(
                ExpectedConditions.elementToBeClickable(employeeNameField));
        empField.click();
        empField.sendKeys(employeeHint);

        // Brief pause — gives the server time to return autocomplete suggestions
        // before the explicit wait starts polling for the dropdown
        try { Thread.sleep(2500); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Wait for the dropdown container to appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(autoCompleteDropdown));

        // Wait for the first option to be clickable, then select it
        wait.until(ExpectedConditions.elementToBeClickable(firstAutoOption)).click();

        // 3. Status — only continues after suggestion is selected above
        wait.until(ExpectedConditions.elementToBeClickable(statusDropdown)).click();
        wait.until(ExpectedConditions.elementToBeClickable(dropdownOption("Enabled"))).click();

        // 4. Username
        WebElement userField = wait.until(
                ExpectedConditions.elementToBeClickable(usernameInputAdd));
        userField.click();
        userField.clear();
        userField.sendKeys(username);

        // 5. Password
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(confirmPasswordInput).sendKeys(password);
    }

    public void clickSave() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(tableBody));
    }

    public void searchByUsername(String username) {
        WebElement searchField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchUsernameInput));
        searchField.click();
        searchField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        searchField.sendKeys(username);
        driver.findElement(searchButton).click();
        System.out.println("[AdminPage] Searching for: " + username);
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRow));
    }

    public void deleteSearchedUser(String username) {
        wait.until(ExpectedConditions.elementToBeClickable(
                deleteButtonForUser(username))).click();
        wait.until(ExpectedConditions.elementToBeClickable(confirmDeleteButton)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmDeleteButton));
        wait.until(ExpectedConditions.presenceOfElementLocated(tableBody));
    }

    public void resetSearch() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(resetButton)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(recordsCountText));
        } catch (Exception e) {
            System.out.println("[AdminPage] Reset button unavailable — navigating directly.");
            driver.navigate().to(
                    "https://opensource-demo.orangehrmlive.com/web/index.php/admin/viewSystemUsers");
            wait.until(ExpectedConditions.visibilityOfElementLocated(recordsCountText));
        }
    }
}