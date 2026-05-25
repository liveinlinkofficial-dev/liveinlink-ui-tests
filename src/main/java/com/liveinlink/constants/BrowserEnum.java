package com.liveinlink.constants;

public enum BrowserEnum {
    CHROME, FIREFOX, EDGE;

    public static BrowserEnum fromString(String browser) {
        if (browser == null || browser.trim().isEmpty()) {
            return CHROME; // default to chrome
        }
        return BrowserEnum.valueOf(browser.trim().toUpperCase());
    }
}