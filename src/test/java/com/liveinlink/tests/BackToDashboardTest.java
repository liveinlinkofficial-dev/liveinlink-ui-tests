package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.BackToDashboardButton;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Every page with a "← Dashboard" button shows the same highlighted button, and it goes to /dashboard. */
public class BackToDashboardTest extends BaseTest {

    @DataProvider(name = "pagesWithBackButton")
    public Object[][] pagesWithBackButton() {
        return new Object[][] {
                {"/profile-hub?tab=myprofile", "profilehub-back-dashboard"},
                {"/discover-hub",              "back-dashboard"},
                {"/contacts",                  "back-dashboard"},
                {"/photos",                    "back-dashboard"},
                {"/matches",                   "back-dashboard"},
                {"/members",                   "back-dashboard"},
                {"/members/all",               "back-dashboard"},
        };
    }

    @Test
    // 2026-11-16: layout changed on request: logo on its own top row, all links (Dashboard first) on the row below
    public void verifyMembersDashboardButtonIsInLinkRowBelowLogo() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        BackToDashboardButton back = new BackToDashboardButton(getDriver(), "back-dashboard").open("/members");
        org.openqa.selenium.WebElement actions = getDriver().findElement(org.openqa.selenium.By.cssSelector("[data-testid='page-header-actions']"));
        Assert.assertFalse(actions.findElements(org.openqa.selenium.By.cssSelector("[data-testid='back-dashboard']")).isEmpty(),
                "Dashboard button should be in the link row under the logo on /members");
    }

    @Test(dataProvider = "pagesWithBackButton")
    public void verifyBackToDashboardIsHighlightedAndNavigates(String path, String testId) {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);

        BackToDashboardButton back = new BackToDashboardButton(getDriver(), testId).open(path);
        Assert.assertTrue(back.isHighlighted(), path + ": ← Dashboard should be a highlighted button, got " + back.describe());

        back.click();
        Assert.assertTrue(back.waitForDashboard(), path + ": should go to /dashboard, URL was " + back.getCurrentUrl());
    }
}
