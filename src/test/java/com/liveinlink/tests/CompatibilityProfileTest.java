package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/** "Compatibility Quiz" is now the Compatibility Profile: renamed everywhere and impossible to miss on the Dashboard. */
public class CompatibilityProfileTest extends BaseTest {

    private WebDriverWait waitFor() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(10));
    }

    private WebElement open(String path, String testId) {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        return waitFor().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='" + testId + "']")));
    }

    @DataProvider(name = "renamedScreens")
    public Object[][] renamedScreens() {
        return new Object[][] { {"/", "landing-hero"}, {"/dashboard", "compat-banner"}, {"/compatibility-quiz", "quiz-top-bar"},
                {"/members", "discover-more-members"}, {"/profile-hub?tab=myinfo", "profilehub-back-dashboard"} };
    }

    @Test(dataProvider = "renamedScreens")
    public void verifyNoScreenSaysQuiz(String path, String readyTestId) {
        setAuthToken(getDriver(), "rename-check");
        open(path, readyTestId);
        String text = (String) ((JavascriptExecutor) getDriver()).executeScript("return document.body.innerText;");
        Assert.assertFalse(text.toLowerCase().contains("quiz"), path + " still says 'quiz': " +
                text.substring(Math.max(0, text.toLowerCase().indexOf("quiz") - 40),
                        Math.min(text.length(), text.toLowerCase().indexOf("quiz") + 40)));
    }

    @Test
    public void verifyBannerIsAtTopOfDashboardAndLeadsToProfile() {
        setAuthToken(getDriver(), "rename-check");   // API fails → treated as "not started"
        WebElement banner = open("/dashboard", "compat-banner");
        waitFor().until(ExpectedConditions.not(ExpectedConditions.attributeToBe(banner, "data-status", "loading")));

        WebElement matchesHeading = getDriver().findElement(By.xpath("//h2[contains(.,\"Today's Matches\")]"));
        Assert.assertTrue(banner.getRect().getY() < matchesHeading.getRect().getY(), "Banner must sit above the dashboard sections");
        Assert.assertTrue(banner.getText().contains("Your Compatibility Profile") && banner.getText().contains("CORE"), banner.getText());
        Assert.assertEquals(getDriver().findElement(By.cssSelector("[data-testid='compat-banner-cta']")).getText(),
                "Build my Compatibility Profile →");

        getDriver().findElement(By.cssSelector("[data-testid='compat-banner-cta']")).click();
        waitFor().until(ExpectedConditions.urlContains("/compatibility-quiz"));
    }

    @Test
    public void verifyQuestionMarkExplainsWhyOnHover() {
        setAuthToken(getDriver(), "rename-check");
        WebElement tip = open("/dashboard", "compat-info");
        new Actions(getDriver()).moveToElement(tip).perform();
        String text = waitFor().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='compat-info-text']"))).getText();
        Assert.assertTrue(text.contains("match %") && text.contains("19"), "Tooltip should explain what and why: " + text);
        Assert.assertEquals(getDriver().findElement(By.cssSelector("[data-testid='compat-info-text']")).getAttribute("role"), "tooltip");
    }

    @Test
    public void verifyMyProfileItemIsHighlightedAndQuestionMarkDoesNotNavigate() {
        setAuthToken(getDriver(), "rename-check");
        WebElement item = open("/dashboard", "profile-section-compatibility");
        Assert.assertTrue(item.getText().contains("Compatibility Profile"), item.getText());
        Assert.assertNotEquals(item.getCssValue("box-shadow"), "none", "Core item should glow / stand out");

        getDriver().findElement(By.cssSelector("[data-testid='profile-section-compat-info']")).click();   // tap the ?
        waitFor().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='profile-section-compat-info-text']")));
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/dashboard"), "Tapping ? must not open the page: " + getDriver().getCurrentUrl());
    }

    // Needs a real token: the banner counts saved topics
    @Test
    public void verifyBannerShowsSavedProgress() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER", linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) throw new SkipException("AUTH_TOKEN_EXISTING_USER not set");
        setAuthToken(getDriver(), token);
        Assert.assertEquals(apiFromBrowser(getDriver(), "POST", "/compatibility/answers",
                "{\"answers\":{\"money_management\":{\"Rent & Utilities\":\"Split 50/50 equally\"},\"chores\":{\"Cooking\":\"Cook together\"}}}"), 200L);
        WebElement banner = open("/dashboard", "compat-banner");
        waitFor().until(ExpectedConditions.attributeToBe(banner, "data-status", "in_progress"));
        Assert.assertEquals(getDriver().findElement(By.cssSelector("[data-testid='compat-banner-count']")).getText(), "2 / 19 topics");
        Assert.assertTrue(getDriver().findElement(By.cssSelector("[data-testid='compat-banner-cta']")).getText().startsWith("Continue (2/19)"));
    }
}
