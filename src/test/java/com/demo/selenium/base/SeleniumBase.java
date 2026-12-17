package com.demo.selenium.base;

import com.aventstack.extentreports.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/** Lớp cha cho các E2E test: đảm bảo AppServer chạy, mở/đóng Chrome cho từng test. */
@ExtendWith(ScreenshotExtension.class)
public abstract class SeleniumBase {

    protected WebDriver driver;

    @BeforeAll
    static void ensureApplicationIsRunning() {
        AppServerBootstrap.ensureStarted();
    }

    @BeforeEach
    void openBrowser() {
        driver = DriverFactory.create();
        DriverManager.setDriver(driver);
    }

    @AfterEach
    void closeBrowser(TestInfo testInfo) {
        try {
            String base64 = ScreenshotExtension.capture(driver,
                    testInfo.getTestClass().map(Class::getSimpleName).orElse("Selenium") + "_"
                            + testInfo.getTestMethod().map(m -> m.getName()).orElse("evidence"));
            ExtentManager.logWithScreenshot(Status.INFO, "Ảnh chụp màn hình cuối test", base64);
        } finally {
            DriverManager.quit();
            driver = null;
        }
    }
}
