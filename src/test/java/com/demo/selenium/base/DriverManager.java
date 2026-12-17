package com.demo.selenium.base;

import org.openqa.selenium.WebDriver;

/** Quản lý WebDriver theo từng thread để Extent Report và test lấy chung một driver. */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
                // trình duyệt có thể đã bị đóng trước đó
            }
        }
        DRIVER.remove();
    }
}
