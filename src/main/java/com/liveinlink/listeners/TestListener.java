package com.liveinlink.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.liveinlink.utils.DriverHolder;
import com.liveinlink.utils.ExtentReportManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;


public class TestListener implements ITestListener {

    // Each thread gets its own ExtentTest instance
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    @Override
    public void onStart(ITestContext context) {
        ExtentReportManager.initReport();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.flushReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentReportManager.getExtent()
                .createTest(result.getMethod().getMethodName());
        extentTest.set(test);
        test.log(Status.INFO, "Test started: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS, "Test passed ✅");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().log(Status.FAIL, "Test failed ❌: " + result.getThrowable());
        // Auto screenshot on failure
        takeScreenshot(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        extentTest.get().log(Status.SKIP, "Test skipped ⚠️: " + result.getThrowable());
    }

    private void takeScreenshot(String testName) {
        try {
            WebDriver driver = DriverHolder.getDriver();
            if (driver == null) return;
            String base64 = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BASE64);
            extentTest.get().addScreenCaptureFromBase64String(
                    base64, "Failure Screenshot — " + testName);
        } catch (Exception e) {
            extentTest.get().log(Status.WARNING,
                    "Could not capture screenshot: " + e.getMessage());
        }
    }
}