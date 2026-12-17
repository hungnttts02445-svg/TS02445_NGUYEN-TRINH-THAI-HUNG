package com.demo.selenium.base;

import com.aventstack.extentreports.Status;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/**
 * JUnit 5 extension: tạo test trong Extent Report + ghi nhận Pass/Fail.
 * Ảnh chụp màn hình được chụp trong @AfterEach của SeleniumBase (trước khi quit driver)
 * và nhúng base64 vào report.
 */
public class ScreenshotExtension implements BeforeEachCallback, TestWatcher, AfterEachCallback {

    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    @Override
    public void beforeEach(ExtensionContext context) {
        ExtentManager.startTest(context.getDisplayName(), context.getRequiredTestClass().getSimpleName());
        ExtentManager.log(Status.INFO, "Bắt đầu test: " + context.getDisplayName());
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentManager.log(Status.PASS, "Test PASSED: " + context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String message = cause == null ? "Test failed" : cause.getClass().getSimpleName() + ": " + cause.getMessage();
        ExtentManager.log(Status.FAIL, "Test FAILED: " + message);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        ExtentManager.log(Status.SKIP, "Test ABORTED: " + context.getDisplayName());
    }

    @Override
    public void testDisabled(ExtensionContext context, java.util.Optional<String> reason) {
        ExtentManager.log(Status.SKIP, "Test DISABLED: " + context.getDisplayName());
    }

    @Override
    public void afterEach(ExtensionContext context) {
        ExtentManager.flush();
    }

    /**
     * Chụp màn hình hiện tại, lưu file PNG vào thư mục screenshots/ và trả về chuỗi base64.
     * Trả về null nếu driver chưa sẵn sàng hoặc không chụp được.
     */
    public static String capture(WebDriver driver, String label) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Paths.get(TestConfig.screenshotDir());
            Files.createDirectories(dir);
            String safeLabel = label == null ? "evidence" : label.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = safeLabel + "_" + LocalDateTime.now().format(FILE_TIME) + ".png";
            Path file = dir.resolve(fileName);
            Files.write(file, bytes);
            ExtentManager.log(Status.INFO, "Screenshot: " + file.toAbsolutePath());
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            ExtentManager.log(Status.WARNING, "Không chụp được screenshot: " + e.getMessage());
            return null;
        }
    }
}
