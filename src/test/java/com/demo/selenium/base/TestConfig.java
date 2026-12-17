package com.demo.selenium.base;

import java.net.URI;

/**
 * Cấu hình chung cho bộ test Selenium.
 * Có thể override bằng system property: -Dbase.url=..., -Dheadless=false, -Dscreenshot.dir=...
 */
public final class TestConfig {

    private TestConfig() {
    }

    public static String baseUrl() {
        String url = System.getProperty("base.url",
                System.getenv().getOrDefault("BASE_URL", "http://localhost:8080"));
        return url.replaceAll("/+$", "");
    }

    public static int port() {
        try {
            URI uri = URI.create(baseUrl());
            return uri.getPort() > 0 ? uri.getPort() : 8080;
        } catch (Exception e) {
            return 8080;
        }
    }

    public static boolean headless() {
        String property = System.getProperty("headless");
        if (property != null) {
            return !"false".equalsIgnoreCase(property);
        }
        if ("true".equalsIgnoreCase(System.getenv("CI"))) {
            return true;
        }
        String env = System.getenv("HEADLESS");
        return env == null || !"false".equalsIgnoreCase(env);
    }

    public static String screenshotDir() {
        return System.getProperty("screenshot.dir", "screenshots");
    }

    public static String extentReportDir() {
        return System.getProperty("extent.report.dir", "target/extent-reports");
    }
}
