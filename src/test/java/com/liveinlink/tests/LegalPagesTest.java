package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LandingPage;
import com.liveinlink.pages.LegalPage;
import com.liveinlink.pages.LoginPage;
import com.liveinlink.pages.ProfileHubPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/** Terms + Privacy pages, the signup checkbox, and where the links live. No login needed except the last test. */
public class LegalPagesTest extends BaseTest {

    private static final String VERSION = "2026-11-16";   // = LegalTerms.CURRENT_VERSION

    @DataProvider(name = "docs")
    public Object[][] docs() {
        return new Object[][]{{"privacy", "Privacy Policy", "terms"}, {"terms", "Terms of Service", "privacy"}};
    }

    @Test(dataProvider = "docs")
    public void verifyLegalPageOpensWithoutLogin(String doc, String title, String other) {
        LegalPage page = new LegalPage(getDriver()).open(doc);
        Assert.assertEquals(page.getTitle(), title);
        Assert.assertTrue(page.getVersionText().contains(VERSION), page.getVersionText());
        Assert.assertTrue(page.getSectionCount() >= 6, "sections: " + page.getSectionCount());
        Assert.assertTrue(page.hasContact(), "Grievance Officer / contact section");
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/" + doc), "Must not bounce to /login");
        page.clickOtherDoc();
        page.waitForDoc(other);
    }

    @Test
    public void verifyPrivacyPolicyMentionsKeyFacts() {
        String body = new LegalPage(getDriver()).open("privacy").getBodyText();
        for (String must : new String[]{"18", "Digital Personal Data Protection Act", "Delete Account", "verification selfie"}) {
            Assert.assertTrue(body.contains(must), "Privacy Policy should mention: " + must);
        }
    }

    @Test(dataProvider = "docs")
    public void verifyLegalPageFitsPhoneWidth(String doc, String title, String other) {
        setViewport(375, 812);   // true phone width (window resize stops at ~500px in headless Chrome)
        LegalPage page = new LegalPage(getDriver()).open(doc);
        Assert.assertFalse(page.hasHorizontalScroll(), doc + " should not scroll sideways on a phone");
    }

    @Test
    public void verifySendOtpNeedsTermsTicked() {
        LoginPage login = new LoginPage(getDriver()).load();
        login.enterPhoneNumber("+919876543210");
        Assert.assertFalse(login.isTermsAccepted(), "Box must start unticked");
        Assert.assertFalse(login.isSendOtpEnabled(), "Send OTP disabled until Terms accepted");
        login.acceptTerms();
        Assert.assertTrue(login.isSendOtpEnabled(), "Ticking enables Send OTP");
    }

    // Links open in a new tab so the half-filled signup isn't lost
    @Test(dataProvider = "docs")
    public void verifyCheckboxLinksOpenInNewTab(String doc, String title, String other) {
        LoginPage login = new LoginPage(getDriver()).load();
        String[] link = login.getLegalLink(doc);
        Assert.assertTrue(link[0].endsWith("/" + doc), "href: " + link[0]);
        Assert.assertEquals(link[1], "_blank");
    }

    @Test(dataProvider = "docs")
    public void verifyLandingFooterLinks(String doc, String title, String other) {
        LandingPage landing = new LandingPage(getDriver()).load();
        landing.click("landing-" + doc);
        new LegalPage(getDriver()).waitForDoc(doc);
    }

    @Test
    public void verifyMyAccountShowsLegalCard() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER", linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) throw new SkipException("AUTH_TOKEN_EXISTING_USER not set");
        setAuthToken(getDriver(), token);
        new ProfileHubPage(getDriver()).loadMyAccountTab();
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
        Assert.assertFalse(w.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='account-legal-status']"))).getText().isBlank());
        Assert.assertTrue(getDriver().findElement(By.cssSelector("[data-testid='account-terms-link']")).getAttribute("href").endsWith("/terms"));
    }
}
