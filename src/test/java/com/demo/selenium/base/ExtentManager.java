package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;

/** Extent Report dùng chung cho toàn bộ bộ test Selenium (xuất HTML + nhúng ảnh base64). */
public final class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            File reportDir = new File(TestConfig.extentReportDir());
            if (!reportDir.exists() && !reportDir.mkdirs()) {
                throw new IllegalStateException("Không tạo được thư mục report: " + reportDir.getAbsolutePath());
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(
                    new File(reportDir, "selenium-report.html").getAbsolutePath());
            spark.config().setReportName("Clinic Schedule Mini - Selenium E2E Report");
            spark.config().setDocumentTitle("SOF309 - Selenium Test Report");
            spark.config().setTimelineEnabled(true);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Clinic Schedule Mini (SOF309)");
            extent.setSystemInfo("Base URL", TestConfig.baseUrl());
            extent.setSystemInfo("Browser", "Chrome (headless=" + TestConfig.headless() + ")");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    public static void startTest(String testName, String description) {
        CURRENT_TEST.set(getInstance().createTest(testName, description));
    }

    public static ExtentTest getTest() {
        return CURRENT_TEST.get();
    }

    public static void log(Status status, String message) {
        if (getTest() != null) {
            getTest().log(status, message);
        }
    }

    public static void logWithScreenshot(Status status, String message, String base64Image) {
        if (getTest() == null) {
            return;
        }
        if (base64Image == null) {
            getTest().log(status, message);
        } else {
            getTest().log(status, message,
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Image, "screenshot").build());
        }
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
