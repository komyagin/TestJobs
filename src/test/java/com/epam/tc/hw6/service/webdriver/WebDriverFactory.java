package com.epam.tc.hw6.service.webdriver;

import java.net.MalformedURLException;
import java.net.URL;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

public final class WebDriverFactory {
    private static final String GRID_URL_PROPERTY = "selenium.grid.url";
    private static final String GRID_URL_ENV = "SELENIUM_GRID_URL";
    private static final String DEFAULT_GRID_URL = "http://localhost:4444/wd/hub";

    private WebDriverFactory() {
    }

    public static WebDriver createWebDriver(final Browser browser) {
        String gridUrl = System.getProperty(GRID_URL_PROPERTY,
            System.getenv().getOrDefault(GRID_URL_ENV, DEFAULT_GRID_URL));
        try {
            return new RemoteWebDriver(new URL(gridUrl), createCapabilities(browser));
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    private static Capabilities createCapabilities(final Browser browser) {
        switch (browser) {
            case CHROME:
                return createChromeCapabilities();
            case FIREFOX:
                return createFirefoxCapabilities();
            default:
                throw new UnsupportedBrowserException();
        }
    }

    private static Capabilities createChromeCapabilities() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--disable-dev-shm-usage"); // overcome limited resource problems
        options.addArguments("--no-sandbox");
        return options;
    }

    private static Capabilities createFirefoxCapabilities() {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--headless");
        return options;
    }
}
