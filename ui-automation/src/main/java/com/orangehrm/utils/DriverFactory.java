package com.orangehrm.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

/**
 * Thread-safe factory for {@link WebDriver} instances.
 * Each thread owns exactly one driver stored in a {@link ThreadLocal}.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    /**
     * Initialises a browser session for the current thread.
     * Supported values: {@code "chrome"} (default), {@code "firefox"}, {@code "edge"}.
     */
    public static void initDriver(String browser) {
        WebDriver webDriver;
        switch (browser.toLowerCase()) {
            case "firefox":
                webDriver = new FirefoxDriver();
                break;
            case "edge":
                webDriver = new EdgeDriver();
                break;
            default:
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--disable-blink-features=AutomationControlled");
                webDriver = new ChromeDriver(options);
                break;
        }
        webDriver.manage().window().maximize();
        DRIVER_THREAD_LOCAL.set(webDriver);
    }

    /** Quits the browser and removes the driver from the {@link ThreadLocal}. */
    public static void quitDriver() {
        WebDriver webDriver = DRIVER_THREAD_LOCAL.get();
        if (webDriver != null) {
            webDriver.quit();
            DRIVER_THREAD_LOCAL.remove();
        }
    }
}