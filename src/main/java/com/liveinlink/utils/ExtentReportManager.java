package com.liveinlink.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExtentReportManager {

    private static ExtentReports extent;
    private static String reportPath;

    public static void initReport() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        reportPath = "reports/LiveInLink_Report_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("LiveInLink Test Report");
        spark.config().setReportName("UI Automation Report");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("App", "LiveInLink");
        extent.setSystemInfo("Environment", "Local");
        // Remove ConfigReader import, use ConfigEnum instead
        extent.setSystemInfo("Browser", ConfigEnum.valueOf(ConfigEnum.BROWSER));
        extent.setSystemInfo("Tester", "Azad Pratap Singh");
    }

    public static ExtentReports getExtent() {
        return extent;
    }

    public static String getReportPath() {
        return reportPath;
    }

    public static void flushReport() {
        if (extent != null) extent.flush();
    }
}
