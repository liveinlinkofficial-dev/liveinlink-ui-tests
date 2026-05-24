package com.liveinlink.driver;

import org.openqa.selenium.WebDriver;

public abstract class DriverManagerAbstract {

    protected WebDriver driver;

    public abstract WebDriver createDriver();

    public WebDriver getDriver() {
        if (driver == null) {
            driver = createDriver();
        }
        return driver;
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}