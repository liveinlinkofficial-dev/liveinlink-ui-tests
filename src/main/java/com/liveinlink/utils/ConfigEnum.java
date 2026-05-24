package com.liveinlink.utils;

public enum ConfigEnum {
    BROWSER,
    ENVIRONMENT,
    BASE_URL,
    WAIT_TIMEOUT,
    HEADLESS;

    private static java.util.Properties props;

    static {
        try {
            props = new java.util.Properties();
            props.load(ConfigEnum.class.getClassLoader()
                    .getResourceAsStream("config.properties"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    // mirrors your company's ConfigEnum.valueOf(ConfigEnum.BROWSER) pattern
    public static String valueOf(ConfigEnum key) {
        return props.getProperty(key.name(), "");
    }
}
