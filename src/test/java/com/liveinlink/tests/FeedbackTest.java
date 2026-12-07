package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/** #19 in-app feedback button. */
public class FeedbackTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }
    private void go(String token, String path) {
        if (token != null) setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
    }

    @DataProvider(name = "publicPages")
    public Object[][] publicPages() { return new Object[][]{{"/"}, {"/login"}, {"/terms"}}; }

    @Test(dataProvider = "publicPages")
    public void verifyNotShownOnPublicPages(String path) {
        go("x.y.bad", path);
        w().until(d -> d.findElements(By.tagName("button")).size() > 0);
        Assert.assertTrue(getDriver().findElements(id("feedback-open")).isEmpty(), path);
    }

    @Test
    public void verifyFormRulesAndFailureKeepsText() {
        go("x.y.bad", "/members");
        w().until(ExpectedConditions.elementToBeClickable(id("feedback-open"))).click();
        Assert.assertFalse(getDriver().findElement(id("feedback-send")).isEnabled(), "empty");
        getDriver().findElement(id("feedback-message")).sendKeys("hi");
        Assert.assertFalse(getDriver().findElement(id("feedback-send")).isEnabled(), "too short");
        getDriver().findElement(id("feedback-cat-IDEA")).click();
        Assert.assertEquals(getDriver().findElement(id("feedback-cat-IDEA")).getAttribute("aria-pressed"), "true");
        getDriver().findElement(id("feedback-message")).sendKeys(" there, add dark mode toggle");
        Assert.assertEquals(getDriver().findElement(id("feedback-counter")).getText(), "30/2000");
        getDriver().findElement(id("feedback-send")).click();
        Assert.assertTrue(w().until(ExpectedConditions.visibilityOfElementLocated(id("feedback-error"))).getText().contains("Couldn't send"));
        Assert.assertTrue(getDriver().findElement(id("feedback-message")).getAttribute("value").startsWith("hi there"), "text kept");
    }

    @Test
    public void verifyRealSendShowsThanks() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        go(token, "/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("feedback-open"))).click();
        getDriver().findElement(id("feedback-message")).sendKeys("UI test feedback: please ignore");
        getDriver().findElement(id("feedback-send")).click();
        w().until(ExpectedConditions.visibilityOfElementLocated(id("feedback-thanks")));
    }

    // Bug 2026-11-19: the Feedback button (then bottom-left) covered the Dashboard sidebar Logout button
    @DataProvider(name = "screens")
    public Object[][] screens() { return new Object[][]{{1280, 800}, {390, 760}}; }

    @Test(dataProvider = "screens")
    public void verifyFeedbackButtonNeverCoversLogout(int width, int height) {
        setViewport(width, height);
        go("x.y.bad", "/dashboard");
        org.openqa.selenium.WebElement logout = w().until(ExpectedConditions.visibilityOfElementLocated(id("dashboard-logout")));
        org.openqa.selenium.WebElement fab = getDriver().findElement(id("feedback-open"));
        org.openqa.selenium.Rectangle a = logout.getRect(), b = fab.getRect();
        boolean overlap = a.x < b.x + b.width && b.x < a.x + a.width && a.y < b.y + b.height && b.y < a.y + a.height;
        Assert.assertFalse(overlap, "Feedback button overlaps Logout at " + width + "px");
        logout.click();                                   // would throw ElementClickInterceptedException if covered
        w().until(ExpectedConditions.urlContains("/login"));
    }
}
