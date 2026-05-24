package com.liveinlink.constants;

public enum BrowserEnum {
    CHROME, FIREFOX, EDGE;

    public static BrowserEnum fromString(String browser) {
        return BrowserEnum.valueOf(browser.toUpperCase());
    }
}
