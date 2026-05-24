package com.liveinlink.driver;

import com.liveinlink.constants.BrowserEnum;

public class DriverManagerFactory {

    // Factory method — returns the right driver manager based on browser
    public static DriverManagerAbstract getManager(BrowserEnum browser) {
        switch (browser) {
            case CHROME:
                return new ChromeDriverManager();
            case FIREFOX:
                return new FirefoxDriverManager();
            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }
    }
}