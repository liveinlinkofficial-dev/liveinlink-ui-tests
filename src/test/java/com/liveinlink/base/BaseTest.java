package com.liveinlink.base;

import com.liveinlink.constants.BrowserEnum;
import com.liveinlink.driver.DriverManagerAbstract;
import com.liveinlink.driver.DriverManagerFactory;
import com.liveinlink.utils.ConfigEnum;
import com.liveinlink.utils.DriverHolder;
import com.liveinlink.utils.ExtentReportManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;


public class BaseTest {

    public static final Logger logger = Logger.getLogger(BaseTest.class.getName());

    // ── Report folder ──────────────────────────────────────────────────────
    protected static String reportsFolder;
    protected static String reportName = "";

    // ── ThreadLocal — parallel safe ────────────────────────────────────────
    private final ThreadLocal<DriverManagerAbstract> driverManager =
            new ThreadLocal<>();
    private final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();
    private static final ThreadLocal<Boolean> isFail =
            ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Integer> count =
            ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<ArrayList<Throwable>> exceptions =
            ThreadLocal.withInitial(ArrayList::new);

    // ── Suite-level shared data ────────────────────────────────────────────
    public static LinkedHashMap<String, String> linkedHashMapXmlValues =
            new LinkedHashMap<>();

    // ── Test counters ──────────────────────────────────────────────────────
    public static AtomicInteger totalTestCasesCount = new AtomicInteger(0);
    public static AtomicInteger passTestCasesCount  = new AtomicInteger(0);
    public static AtomicInteger failTestCasesCount  = new AtomicInteger(0);
    public static AtomicInteger skipTestCasesCount  = new AtomicInteger(0);

    public static LinkedHashMap<String, String> linkedHashMapAuthAccountData =
            new LinkedHashMap<>();

    static {
        // Load auth tokens into map at suite start
        linkedHashMapAuthAccountData.put(
                "AUTH_TOKEN_NEW_USER",
                ConfigEnum.valueOf(ConfigEnum.AUTH_TOKEN_NEW_USER));
        linkedHashMapAuthAccountData.put(
                "AUTH_TOKEN_EXISTING_USER",
                ConfigEnum.valueOf(ConfigEnum.AUTH_TOKEN_EXISTING_USER));
    }

    public synchronized void setAuthTokenAndNavigate(
            WebDriver webDriver, String token, String path) {
        setAuthToken(webDriver, token);
        webDriver.get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        logger.info("Navigated to: " + path);
    }

    // ── Getters / Setters ──────────────────────────────────────────────────
    private void setDriverManager(DriverManagerAbstract dm) {
        driverManager.set(dm);
    }
    private DriverManagerAbstract getDriverManager() {
        return driverManager.get();
    }
    private void setDriver(WebDriver wd) {
        driver.set(wd);
    }
    protected WebDriver getDriver() {
        return driver.get();
    }

    protected synchronized void setIsFail(Boolean fail) {
        isFail.set(fail);
    }
    protected synchronized Boolean getIsFail() {
        return isFail.get();
    }
    protected synchronized void setCount(Integer c) {
        count.set(c);
    }
    protected synchronized Integer getCount() {
        return count.get();
    }
    protected synchronized void addException(Throwable t) {
        exceptions.get().add(t);
    }
    protected synchronized void setExceptions() {
        exceptions.set(new ArrayList<>());
    }
    protected synchronized ArrayList<Throwable> getExceptions() {
        return exceptions.get();
    }

    public void removeDriver()        { driver.remove(); }
    public void removeDriverManager() { driverManager.remove(); }
    public void removeIsFail()        { isFail.remove(); }
    public void removeCount()         { count.remove(); }
    public void removeExceptions()    { exceptions.remove(); }

    protected boolean isLocal() {
        return ConfigEnum.valueOf(ConfigEnum.ENVIRONMENT)
                .equalsIgnoreCase("local");
    }

    public WebDriver getDriverForListener() {
        return getDriver();
    }

    // ── @BeforeSuite — reads from testng.xml ───────────────────────────────
    @BeforeSuite(alwaysRun = true)
    @Parameters({"ENVIRONMENT", "BROWSER", "BASE_URL"})
    public void readSuiteConfigFromXml(
            @Optional("local")               String environment,
            @Optional("chrome")              String browser,
            @Optional("http://localhost:5174") String baseUrl) {

        linkedHashMapXmlValues.put("ENVIRONMENT", environment);
        linkedHashMapXmlValues.put("BROWSER",      browser);
        linkedHashMapXmlValues.put("BASE_URL",      baseUrl);

        logger.info("Suite started | Environment: " + environment +
                " | Browser: " + browser + " | URL: " + baseUrl);
    }

    public synchronized void setAuthToken(WebDriver webDriver, String token) {
        webDriver.get(ConfigEnum.valueOf(ConfigEnum.BASE_URL));
        ((JavascriptExecutor) webDriver).executeScript(
                "window.localStorage.setItem('token', arguments[0]);", token);
    }

    @BeforeSuite(alwaysRun = true)
    public void initReport() {
        reportsFolder = "reports/";
        ExtentReportManager.initReport();
        logger.info("Extent report initialized");
    }

    // ── @BeforeMethod — starts browser ────────────────────────────────────
    @BeforeMethod(alwaysRun = true)
    protected synchronized void startDriver(Method method) {
        BrowserEnum browser = BrowserEnum.fromString(
                ConfigEnum.valueOf(ConfigEnum.BROWSER));
        setDriverManager(DriverManagerFactory.getManager(browser));
        setDriver(getDriverManager().getDriver());
        DriverHolder.setDriver(getDriverManager().getDriver());
        logger.info("startDriver → Thread: " + Thread.currentThread().getName() +
                " | Test: " + method.getName());
    }

    // ── @AfterMethod — quits browser ──────────────────────────────────────
    @AfterMethod(alwaysRun = true)
    protected synchronized void quitDriver(ITestResult result) {
        // update counters
        if (result.getStatus() == ITestResult.SUCCESS)
            passTestCasesCount.incrementAndGet();
        else if (result.getStatus() == ITestResult.FAILURE)
            failTestCasesCount.incrementAndGet();
        else if (result.getStatus() == ITestResult.SKIP)
            skipTestCasesCount.incrementAndGet();
        totalTestCasesCount.incrementAndGet();

        setIsFail(Boolean.FALSE);
        setExceptions();

        logger.info("quitDriver → Thread: " + Thread.currentThread().getName() +
                " | Status: " + (result.getStatus() == ITestResult.SUCCESS ? "PASS" : "FAIL/SKIP"));

        try {
            if (getDriverManager() != null) { // ← null check added
                getDriverManager().quitDriver();
            }
        } catch (Exception e) {
            logger.warning("Driver already closed: " + e.getMessage());
        } finally {
            removeDriver();
            removeDriverManager();
            DriverHolder.removeDriver();
        }
    }

    // ── @AfterSuite — flush report + upload to S3 ─────────────────────────
    @AfterSuite(alwaysRun = true)
    public void testClosure() {
        ExtentReportManager.flushReport();
        logger.info("Suite finished | Total: " + totalTestCasesCount.get() +
                " | Pass: " + passTestCasesCount.get() +
                " | Fail: " + failTestCasesCount.get() +
                " | Skip: " + skipTestCasesCount.get());

        // TODO: uncomment when AWS is ready
        // AwsUtils.getInstance().uploadReportToS3(
        //     reportsFolder, ExtentReportManager.getReportPath());
    }
}

