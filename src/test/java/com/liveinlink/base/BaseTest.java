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
        // App keys are lil_token + lil_user; ProtectedRoute needs BOTH to treat the user as logged in
        ((JavascriptExecutor) webDriver).executeScript(
                "window.localStorage.setItem('lil_token', arguments[0]);" +
                "window.localStorage.setItem('lil_user', arguments[1]);",
                token,
                "{\"id\":\"" + userIdFromToken(token) + "\",\"fullName\":\"Azad Pratap Singh\"}");
    }

    /**
     * Calls the backend from inside the browser with the logged-in lil_token (call after setAuthToken).
     * Used to put saved data in a known state before a UI check. Returns the HTTP status.
     */
    public long apiFromBrowser(WebDriver webDriver, String method, String path, String jsonBody) {
        String apiBase = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        Object status = ((JavascriptExecutor) webDriver).executeAsyncScript(
                "const done = arguments[arguments.length - 1];" +
                "fetch(arguments[0] + arguments[1], { method: arguments[2], body: arguments[3]," +
                "  headers: { 'Content-Type': 'application/json'," +
                "             'Authorization': 'Bearer ' + localStorage.getItem('lil_token') } })" +
                ".then(r => done(r.status)).catch(() => done(-1));",
                apiBase, path, method, jsonBody);
        return ((Number) status).longValue();
    }

    /**
     * Skips (with the reason) when the logged-in account's "looking for" hides this gender — search and matches
     * correctly only show genders the account is looking for (2026-11-26: a "man looking for men" account made
     * tests expecting women fail). Call after setAuthToken.
     */
    protected void requireAccountSees(String gender, String why) {
        String apiBase = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        Object looking = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "const done = arguments[arguments.length - 1];" +
                "fetch(arguments[0] + '/users/profile', { headers: { 'Authorization': 'Bearer ' + localStorage.getItem('lil_token') } })" +
                ".then(r => r.json()).then(p => done((p.lookingFor || []).join(','))).catch(() => done(''));", apiBase);
        String l = String.valueOf(looking);
        if (!l.isEmpty() && !l.contains(gender) && !l.contains("EVERYONE")) {
            throw new org.testng.SkipException(why + ": this account is looking for [" + l + "], so " + gender
                    + " members are (correctly) hidden. Use an account looking for everyone.");
        }
    }

    /** GET from inside the browser with the logged-in token; returns the response body text ("" on failure). */
    protected String apiGetFromBrowser(String path) {
        String apiBase = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        Object body = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "const done = arguments[arguments.length - 1];" +
                "fetch(arguments[0] + arguments[1], { headers: { 'Authorization': 'Bearer ' + localStorage.getItem('lil_token') } })" +
                ".then(r => r.ok ? r.text() : '').then(done).catch(() => done(''));", apiBase, path);
        return String.valueOf(body);
    }

    /** JWT "sub" claim = user id; lil_user.id must match it, and it changes on every re-signup. */
    protected static String userIdFromToken(String token) {
        try {
            String payload = new String(java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]),
                    java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"sub\"\\s*:\\s*\"([^\"]+)\"").matcher(payload);
            return m.find() ? m.group(1) : "unknown";
        } catch (RuntimeException e) {
            return "unknown";   // deliberately invalid tokens in negative tests
        }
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

    // ── Account answers snapshot (2026-11-26) ────────────────────────────────
    // Several tests overwrite the REAL account's Compatibility / Personality answers (to start from a known state).
    // Save them when the suite starts and put them back when it ends, even if tests fail.
    private static final String[] ANSWER_ENDPOINTS = {"/compatibility/answers", "/users/onboarding"};
    private static final java.util.Map<String, String> answersSnapshot = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile String snapshotToken;

    protected static java.net.http.HttpResponse<String> callApi(String method, String path, String token, String body) throws Exception {
        String apiBase = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        java.net.http.HttpRequest.Builder b = java.net.http.HttpRequest.newBuilder(java.net.URI.create(apiBase + path))
                .timeout(java.time.Duration.ofSeconds(10)).header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json");
        b = "POST".equals(method) ? b.POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)) : b.GET();
        return java.net.http.HttpClient.newHttpClient().send(b.build(), java.net.http.HttpResponse.BodyHandlers.ofString());
    }

    @BeforeSuite(alwaysRun = true)
    public void snapshotAccountAnswers() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) return;
        try {
            for (String path : ANSWER_ENDPOINTS) {
                var r = callApi("GET", path, token, null);
                if (r.statusCode() != 200) return;          // expired token etc.: nothing to protect, nothing to restore
                answersSnapshot.put(path, r.body());
            }
            snapshotToken = token;
            logger.info("Saved the account's answers; they are restored after the suite");
        } catch (Exception e) {
            logger.warning("Could not snapshot account answers: " + e.getMessage());
        }
    }

    @AfterSuite(alwaysRun = true)
    public void restoreAccountAnswers() {
        if (snapshotToken == null) return;
        for (String path : ANSWER_ENDPOINTS) {
            try {
                var r = callApi("POST", path, snapshotToken, answersSnapshot.get(path));
                if (r.statusCode() != 200) logger.warning("Restore " + path + " → " + r.statusCode() + " " + r.body());
            } catch (Exception e) {
                logger.warning("Could not restore " + path + ": " + e.getMessage());
            }
        }
        snapshotToken = null;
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

    /**
     * Real narrow viewports. Headless Chrome won't shrink the WINDOW below ~500px, so setSize(375, ...) silently
     * tests 500px. Chrome's device emulation (CDP) gives a true phone width; other browsers fall back to setSize.
     */
    protected void setViewport(int width, int height) {
        WebDriver d = getDriver();
        if (d instanceof org.openqa.selenium.chromium.HasCdp cdp) {
            cdp.executeCdpCommand("Emulation.setDeviceMetricsOverride", java.util.Map.of(
                    "width", width, "height", height, "deviceScaleFactor", 1, "mobile", width < 768));
        } else {
            d.manage().window().setSize(new org.openqa.selenium.Dimension(width, height));
        }
    }

    /**
     * Makes the browser answer some API calls itself (no real login needed). Call AFTER setAuthToken and BEFORE loading
     * the page. Each rule: {"GET", "/users/profile", "{json}"} — path is matched at the end of the URL, query ignored.
     * Other calls still go to the real backend. What the app sent is recorded in window.__sent ("METHOD /path body").
     */
    protected void fakeApi(String[]... rules) {
        StringBuilder r = new StringBuilder("[");
        for (String[] rule : rules) {
            String re = rule[1].replace("/", "\\/") + "$";
            r.append("['").append(rule[0]).append("', /").append(re).append("/, ").append(rule[2]).append("],");
        }
        r.append("]");
        String js = "(() => { const Real = window.XMLHttpRequest; const fakes = " + r + "; window.__sent = [];"
                + " class X extends Real {"
                + "  open(m, u, ...a) { this._m = String(m).toUpperCase(); this._u = String(u); return super.open(m, u, ...a); }"
                + "  send(b) { const f = fakes.find(([m, re]) => m === this._m && re.test(this._u.split('?')[0]));"
                + "   if (!f) return super.send(b);"
                + "   window.__sent.push(this._m + ' ' + this._u.split('/api')[1] + ' ' + (typeof b === 'string' ? b : ''));"
                + "   const body = JSON.stringify(f[2]);"
                + "   const def = (k, v) => Object.defineProperty(this, k, { configurable: true, get: () => v });"
                + "   def('readyState', 4); def('status', 200); def('statusText', 'OK'); def('responseText', body); def('response', body);"
                + "   def('responseURL', this._u); this.getAllResponseHeaders = () => 'content-type: application/json\\r\\n';"
                + "   setTimeout(() => { this.onreadystatechange && this.onreadystatechange(); this.onloadend && this.onloadend(); }, 30); } }"
                + " window.XMLHttpRequest = X; })();";
        ((org.openqa.selenium.chromium.HasCdp) getDriver()).executeCdpCommand(
                "Page.addScriptToEvaluateOnNewDocument", java.util.Map.of("source", js));
    }

    /** Waits until CSS animations/transitions on the page have finished (e.g. slide-in screens). */
    protected void waitForAnimations() {
        new org.openqa.selenium.support.ui.WebDriverWait(getDriver(), java.time.Duration.ofSeconds(5)).until(d ->
                Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                        "return document.getAnimations().every(a => a.playState !== 'running');")));
    }
}
