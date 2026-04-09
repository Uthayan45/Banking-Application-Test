package com.banking.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.banking.config.ConfigReader;
import com.banking.utils.DateUtils;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;

public class TestListener implements ITestListener {

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        try {
            File reportDir = new File("test-output/reports");
            File screenshotDir = new File("screenshots");

            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }

            String reportPath;
            try {
                reportPath = ConfigReader.getProperty("extent.report.path");
            } catch (Exception e) {
                reportPath = "test-output/reports/ExtentReport.html";
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setDocumentTitle("Banking Automation Test Report");
            sparkReporter.config().setReportName("Banking Web Application Test Results");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("User", System.getProperty("user.name"));

        } catch (Exception e) {
            System.err.println("Extent report initialization failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (extentReports != null) {
            ExtentTest test = extentReports.createTest(
                    result.getTestClass().getName() + " - " + result.getMethod().getMethodName()
            );
            extentTest.set(test);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (extentTest.get() != null) {
            extentTest.get().log(Status.PASS, "Test Passed: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (extentTest.get() != null) {
            extentTest.get().log(Status.FAIL, "Test Failed: " + result.getMethod().getMethodName());

            if (result.getThrowable() != null) {
                extentTest.get().log(Status.FAIL, result.getThrowable());
            }

            try {
                Object driverObject = result.getTestContext().getAttribute("driver");
                if (driverObject instanceof WebDriver) {
                    String screenshotPath = captureScreenshot((WebDriver) driverObject,
                            result.getMethod().getMethodName());
                    if (screenshotPath != null) {
                        extentTest.get().addScreenCaptureFromPath(screenshotPath);
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to capture screenshot: " + e.getMessage());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (extentTest.get() != null) {
            extentTest.get().log(Status.SKIP, "Test Skipped: " + result.getMethod().getMethodName());
            if (result.getThrowable() != null) {
                extentTest.get().log(Status.SKIP, result.getThrowable());
            }
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extentReports != null) {
            extentReports.flush();
        }
        extentTest.remove();
    }

    private String captureScreenshot(WebDriver driver, String testName) {
        try {
            File dir = new File("screenshots");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = testName + "_" + DateUtils.getTimestamp() + ".png";
            File destination = new File(dir, fileName);
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(source, destination);

            return destination.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Screenshot capture failed: " + e.getMessage());
            return null;
        }
    }
}