package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

/**
 * 2026-11-26 (owner): (1) the "← Dashboard" button sits in the SAME place on every page — first in the link row under the
 * logo, left-aligned (it used to be on the right on Photos / My Profile, missing on Chat / Pricing / Compatibility);
 * (2) Cancel / Back returns to the page the edit was started from (Dashboard → edit → Cancel → Dashboard), with a fallback
 * when the page was opened directly. Pure frontend, so a dummy login is enough (the server refuses it; pages still render).
 */
public class NavigationConsistencyTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }
    private static By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }
    private String base() { return ConfigEnum.valueOf(ConfigEnum.BASE_URL); }

    private void open(String path) {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(base() + path);
    }

    private void waitPath(String expected) {
        w().until(d -> {
            String u = d.getCurrentUrl().substring(base().length());
            return u.equals(expected);
        });
    }

    @DataProvider(name = "pages")
    public Object[][] pages() {
        return new Object[][] {
                {"/profile-hub?tab=myinfo", "profilehub-back-dashboard"}, {"/photos", "back-dashboard"},
                {"/discover-hub", "back-dashboard"}, {"/contacts", "back-dashboard"}, {"/matches", "back-dashboard"},
                {"/members", "back-dashboard"}, {"/members/all", "back-dashboard"}, {"/discover", "back-dashboard"},
                {"/pricing", "back-dashboard"}, {"/chat", "back-dashboard"}, {"/compatibility-quiz", "back-dashboard"},
                {"/safety", "back-dashboard"}, {"/move-in", "back-dashboard"},
        };
    }

    // Same spot everywhere: first thing in the row under the logo, at the row's left edge, near the top of the page
    @Test(dataProvider = "pages")
    @SuppressWarnings("unchecked")
    public void verifyDashboardButtonIsInTheSamePlace(String path, String testId) {
        open(path);
        WebElement btn = w().until(ExpectedConditions.visibilityOfElementLocated(id(testId)));
        Map<String, Object> m = (Map<String, Object>) ((JavascriptExecutor) getDriver()).executeScript(
                "const b = arguments[0];"
                        + "const row = b.closest(\"[data-testid='page-header-actions'],[data-testid='quiz-dashboard-row']\");"
                        + "if (!row) return {row: false};"
                        + "const logo = row.closest('header')?.querySelector(\"[data-testid='page-header-brand']\")"
                        + "  || document.querySelector(\"[data-testid='quiz-top-bar']\");"
                        + "const br = b.getBoundingClientRect(), rr = row.getBoundingClientRect(), lr = logo.getBoundingClientRect();"
                        + "return {row: true, first: row.querySelector('button') === b, leftGap: Math.round(br.left - rr.left),"
                        + "  belowLogo: br.top >= lr.bottom - 1, top: Math.round(br.top + window.scrollY)};", btn);
        Assert.assertEquals(m.get("row"), true, path + ": Dashboard button must be in the link row under the logo");
        Assert.assertEquals(m.get("first"), true, path + ": Dashboard must be the first button in that row");
        Assert.assertTrue(((Number) m.get("leftGap")).intValue() <= 4, path + ": must be at the left edge, gap " + m.get("leftGap") + "px");
        Assert.assertEquals(m.get("belowLogo"), true, path + ": must be below the logo");
        Assert.assertTrue(((Number) m.get("top")).intValue() < 260, path + ": must be near the top, was at " + m.get("top") + "px");
    }

    @Test
    public void verifyNoDashboardButtonOnTheRightOfTitles() {
        for (String path : new String[] {"/photos", "/profile-hub?tab=myinfo"}) {
            open(path);
            w().until(ExpectedConditions.visibilityOfElementLocated(id("page-header-actions")));
            Assert.assertEquals(getDriver().findElements(By.xpath("//button[contains(., 'Dashboard')]")).size(), 1,
                    path + ": exactly one Dashboard button");
        }
    }

    // ── Cancel goes back to where the edit started ──
    @Test
    public void verifyCancelEditStartedFromDashboardReturnsToDashboard() {
        open("/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("profile-section-basic"))).click();
        w().until(d -> d.getCurrentUrl().contains("/profile-setup?mode=edit"));
        w().until(ExpectedConditions.elementToBeClickable(id("profile-setup-back"))).click();
        waitPath("/dashboard");
    }

    @Test
    public void verifyCancelEditStartedFromMyProfileReturnsToMyProfile() {
        setAuthToken(getDriver(), "x.y.bad");
        fakeApi(new String[] {"GET", "/users/profile", "{fullName: 'Riya Sen', city: 'Pune'}"},
                new String[] {"GET", "/users/onboarding", "{answers: {}}"});
        getDriver().get(base() + "/profile-hub?tab=myinfo");
        w().until(ExpectedConditions.elementToBeClickable(id("info-edit-location"))).click();
        w().until(d -> d.getCurrentUrl().contains("/profile-setup?mode=edit&tab=location"));
        w().until(ExpectedConditions.elementToBeClickable(id("profile-setup-back"))).click();
        waitPath("/profile-hub?tab=myinfo");
    }

    @Test
    public void verifyPersonalityCancelStartedFromDashboardReturnsToDashboard() {
        open("/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("profile-section-onboarding"))).click();
        w().until(d -> d.getCurrentUrl().contains("/onboarding?mode=edit"));
        w().until(ExpectedConditions.elementToBeClickable(id("onboarding-cancel"))).click();
        waitPath("/dashboard");
    }

    @Test
    public void verifyEditOpenedDirectlyCancelsToMyProfile() {
        open("/profile-setup?mode=edit&tab=basic");
        w().until(ExpectedConditions.elementToBeClickable(id("profile-setup-back"))).click();
        waitPath("/profile-hub?tab=myinfo");
    }

    // Pricing: "← Back" returns to where you came from; hidden when that is the Dashboard (the Dashboard button covers it)
    @Test
    public void verifyPricingBackReturnsToMembers() {
        open("/members");
        w().until(ExpectedConditions.elementToBeClickable(id("members-upgrade"))).click();
        w().until(d -> d.getCurrentUrl().endsWith("/pricing"));
        w().until(ExpectedConditions.elementToBeClickable(id("pricing-back"))).click();
        waitPath("/members");
    }

    @Test
    public void verifyPricingOpenedDirectlyHasNoDuplicateBack() {
        open("/pricing");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("back-dashboard")));
        Assert.assertTrue(getDriver().findElements(id("pricing-back")).isEmpty(), "Back would just repeat the Dashboard button");
    }

    // ── 2026-11-26 (owner): every page in the same frame; Dashboard button smaller than the LiveInLink name ──
    @SuppressWarnings("unchecked")
    private Map<String, Object> measure(String path, String testId) {
        open(path);
        WebElement btn = w().until(ExpectedConditions.visibilityOfElementLocated(id(testId)));
        return (Map<String, Object>) ((JavascriptExecutor) getDriver()).executeScript(
                "const b = arguments[0].getBoundingClientRect();"
                        + "const head = document.querySelector(\"header[data-testid='page-header'], [data-testid='quiz-top-bar']\");"
                        + "const h = head.getBoundingClientRect();"
                        + "const logo = (document.querySelector(\"[data-testid='page-header-brand']\") || head).firstElementChild.getBoundingClientRect();"
                        + "return {left: Math.round(h.left), width: Math.round(h.width), btnH: Math.round(b.height), btnW: Math.round(b.width),"
                        + "  logoH: Math.round(logo.height), logoW: Math.round(logo.width)};", btn);
    }

    @Test
    public void verifyEveryPageUsesTheSameFrame() {
        setViewport(1440, 900);
        Map<String, Object> first = null;
        String firstPath = null;
        StringBuilder report = new StringBuilder();
        for (Object[] row : pages()) {
            Map<String, Object> m = measure((String) row[0], (String) row[1]);
            report.append(row[0]).append(" left=").append(m.get("left")).append(" width=").append(m.get("width")).append("; ");
            if (first == null) { first = m; firstPath = (String) row[0]; continue; }
            int dl = Math.abs(((Number) m.get("left")).intValue() - ((Number) first.get("left")).intValue());
            int dw = Math.abs(((Number) m.get("width")).intValue() - ((Number) first.get("width")).intValue());
            Assert.assertTrue(dl <= 2 && dw <= 2, row[0] + " frame differs from " + firstPath + ": " + report);
        }
        Assert.assertTrue(((Number) first.get("width")).intValue() >= 1100, "wide frame on a laptop: " + report);
    }

    @Test(dataProvider = "pages")
    public void verifyDashboardButtonIsSmallerThanTheLogo(String path, String testId) {
        Map<String, Object> m = measure(path, testId);
        Assert.assertTrue(((Number) m.get("btnH")).intValue() < ((Number) m.get("logoH")).intValue(),
                path + ": button height " + m.get("btnH") + " must be under the logo's " + m.get("logoH"));
        Assert.assertTrue(((Number) m.get("btnW")).intValue() < ((Number) m.get("logoW")).intValue(),
                path + ": button width " + m.get("btnW") + " must be under the logo's " + m.get("logoW"));
    }
}
