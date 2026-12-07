package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ProfileHubPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import static com.liveinlink.pages.ProfileHubPage.ABOUT_ME;
import static com.liveinlink.pages.ProfileHubPage.VISIBLE_TO_OTHERS;

/**
 * My Profile tab: About Me / Visible to Others are edited inline
 * (no navigation to /profile-setup), with Save and Cancel.
 *
 * Token: pass -DAUTH_TOKEN_EXISTING_USER=<jwt> (preferred, keeps it out of git),
 * or set AUTH_TOKEN_EXISTING_USER in config.properties.
 */
public class ProfileHubTest extends BaseTest {

    // 2026-11-26: these tests edit the REAL account's About Me / "Visible to others" text. Save before, restore after.
    private static final String[] TEXT_FIELDS = {"bio", "publicDescription", "aboutMe"};
    private static String restoreBody;

    @org.testng.annotations.BeforeClass(alwaysRun = true)
    public void snapshotTexts() throws Exception {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank()) return;
        var r = callApi("GET", "/users/profile", token, null);
        if (r.statusCode() != 200) return;
        StringBuilder b = new StringBuilder("{");
        for (String f : TEXT_FIELDS) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"" + f + "\":(null|\"((?:[^\"\\\\]|\\\\.)*)\")").matcher(r.body());
            String v = m.find() && m.group(2) != null ? m.group(2) : "";   // still JSON-escaped, so it can go straight back
            b.append(b.length() > 1 ? "," : "").append("\"").append(f).append("\":\"").append(v).append("\"");
        }
        restoreBody = b.append("}").toString();
    }

    @org.testng.annotations.AfterClass(alwaysRun = true)
    public void restoreTexts() throws Exception {
        if (restoreBody == null) return;
        var r = callApi("POST", "/users/profile", System.getProperty("AUTH_TOKEN_EXISTING_USER"), restoreBody);
        Assert.assertEquals(r.statusCode(), 200, "could not restore About Me texts: " + r.body());
    }

    private ProfileHubPage loggedInPage() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new ProfileHubPage(getDriver());
    }

    private ProfileHubPage openMyProfileTab() {
        return loggedInPage().loadMyProfileTab();
    }

    // Tab clicks must update ?tab= so Back/Forward and refresh land on the right tab
    @Test
    public void verifyTabClicksUpdateUrlAndBackButtonWorks() {
        ProfileHubPage page = loggedInPage().open("?tab=myprofile");
        Assert.assertTrue(page.isTabSelected("myprofile"));

        page.clickTab("myinfo");
        Assert.assertTrue(page.waitForUrlTab("myinfo"), "URL should change to tab=myinfo");
        Assert.assertTrue(page.isTabSelected("myinfo"));

        page.clickTab("myaccount");
        Assert.assertTrue(page.waitForUrlTab("myaccount"));
        page.clickTab("preferences");
        Assert.assertTrue(page.waitForUrlTab("preferences"));

        page.browserBack();
        Assert.assertTrue(page.waitForUrlTab("myaccount"), "Back should return to My Account");
        Assert.assertTrue(page.isTabSelected("myaccount"));

        page.browserBack();
        Assert.assertTrue(page.waitForUrlTab("myinfo"), "Back again should return to My Info");
        Assert.assertTrue(page.isTabSelected("myinfo"));

        page.browserForward();
        Assert.assertTrue(page.waitForUrlTab("myaccount"), "Forward should go to My Account");
        Assert.assertTrue(page.isTabSelected("myaccount"));
    }

    @Test
    public void verifyBackToDashboardIsAButtonAndNavigates() {
        ProfileHubPage page = loggedInPage().open("?tab=myinfo");
        Assert.assertTrue(page.isBackToDashboardStyledAsButton(), "← Dashboard should have a visible button border");
        page.clickBackToDashboard();
        Assert.assertTrue(page.waitForUrlPath("/dashboard"), "Should navigate to /dashboard");
    }

    @Test
    public void verifyUnknownTabFallsBackToMyProfile() {
        ProfileHubPage page = loggedInPage().open("?tab=does-not-exist");
        Assert.assertTrue(page.isTabSelected("myprofile"), "Unknown ?tab= should show the first tab, My Profile");
    }

    @Test
    public void verifyMyProfileIsFirstTabAndDefault() {
        ProfileHubPage page = loggedInPage().open("");
        Assert.assertEquals(page.getTabOrder(),
                java.util.List.of("myprofile", "myinfo", "myaccount", "preferences"), "Tab order");
        Assert.assertTrue(page.isTabSelected("myprofile"), "/profile-hub with no ?tab= should open My Profile");
    }

    // Regression for useState-inside-.map(): each privacy toggle must flip independently
    @Test
    // 2026-11-21: the switches are real now (#41) and saved immediately; this checks they persist, then restores them
    public void verifyPrivacyTogglesFlipIndependently() {
        ProfileHubPage page = loggedInPage().loadMyAccountTab();
        boolean online = page.isPrivacyToggleOn("showOnline"), incognito = page.isPrivacyToggleOn("incognito");
        try {
            page.clickPrivacyToggle("incognito");
            Assert.assertEquals(page.isPrivacyToggleOn("incognito"), !incognito, "incognito flips");
            Assert.assertEquals(page.isPrivacyToggleOn("showOnline"), online, "showOnline unaffected");
            new org.openqa.selenium.support.ui.WebDriverWait(getDriver(), java.time.Duration.ofSeconds(10)).until(
                    org.openqa.selenium.support.ui.ExpectedConditions.textToBe(org.openqa.selenium.By.cssSelector("[data-testid='privacy-status']"), "Saved"));
            page.loadMyAccountTab();
            new org.openqa.selenium.support.ui.WebDriverWait(getDriver(), java.time.Duration.ofSeconds(10)).until(d ->
                    page.isPrivacyToggleOn("incognito") == !incognito);   // came back from the server
        } finally {
            apiFromBrowser(getDriver(), "POST", "/users/profile", "{\"incognito\":" + incognito + ",\"hideOnline\":" + !online + "}");
        }
    }

    @Test
    public void verifyEditAboutMeOpensInlineEditorWithoutNavigating() {
        ProfileHubPage page = openMyProfileTab();
        page.clickEdit(ABOUT_ME);

        Assert.assertTrue(page.isEditorOpen(ABOUT_ME), "About Me textarea should appear");
        Assert.assertTrue(page.getCurrentUrl().contains("/profile-hub"),
                "Should stay on /profile-hub, but URL was: " + page.getCurrentUrl());
        Assert.assertFalse(page.isEditButtonVisible(ABOUT_ME), "Edit button should hide while editing");
    }

    @Test
    public void verifySaveUpdatesAboutMeText() {
        ProfileHubPage page = openMyProfileTab();
        String newText = "Automation test bio " + System.currentTimeMillis();
        {
            page.clickEdit(ABOUT_ME);
            page.replaceEditorText(ABOUT_ME, newText);
            page.clickSave(ABOUT_ME);

            Assert.assertTrue(page.isEditorClosed(ABOUT_ME), "Editor should close after Save");
            Assert.assertEquals(page.getCardText(ABOUT_ME), newText);

            // Saved via POST /users/profile → must survive a full reload (GET /users/profile)
            page.loadMyProfileTab();
            Assert.assertEquals(page.getCardText(ABOUT_ME), newText, "About Me should persist after reload");
        }
    }

    // Runs with any invalid token: backend answers 403 → page shows a clear message instead of mock data
    @Test
    public void verifyInvalidTokenShowsSessionExpiredMessage() {
        setAuthToken(getDriver(), "invalid-token-for-test");
        ProfileHubPage page = new ProfileHubPage(getDriver()).openMyProfileTabRaw();
        Assert.assertTrue(page.getLoadErrorText().contains("session has expired"),
                "Expected session-expired message, got: " + page.getLoadErrorText());
    }

    @Test
    public void verifyCancelDiscardsAboutMeChanges() {
        ProfileHubPage page = openMyProfileTab();
        String original = page.getCardText(ABOUT_ME);

        page.clickEdit(ABOUT_ME);
        page.replaceEditorText(ABOUT_ME, "This should be discarded");
        page.clickCancel(ABOUT_ME);

        Assert.assertTrue(page.isEditorClosed(ABOUT_ME), "Editor should close after Cancel");
        Assert.assertEquals(page.getCardText(ABOUT_ME), original, "Text should be unchanged after Cancel");
    }

    @Test
    public void verifyAppendToVisibleToOthers() {
        ProfileHubPage page = openMyProfileTab();
        String original = page.getCardText(VISIBLE_TO_OTHERS);
        String suffix = " Also love chess.";

        page.clickEdit(VISIBLE_TO_OTHERS);
        page.appendEditorText(VISIBLE_TO_OTHERS, suffix);
        page.clickSave(VISIBLE_TO_OTHERS);

        // saved text is trimmed, so appending to an empty card gives "Also love chess." (no leading space)
        Assert.assertEquals(page.getCardText(VISIBLE_TO_OTHERS), (original + suffix).trim());
    }

    // Private S3 bucket: the page must get a signed link, otherwise the <img> is a broken 403
    @Test
    public void verifyProfilePhotoIsVisible() {
        ProfileHubPage page = openMyProfileTab();
        if (!page.hasProfilePhotoElement()) {
            throw new org.testng.SkipException("User has no profile photo (initial avatar shown)");
        }
        Assert.assertTrue(page.isProfilePhotoLoaded(), "Profile photo should load, not show as broken/blank");
    }
}
