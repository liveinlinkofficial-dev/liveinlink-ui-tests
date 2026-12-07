package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LandingPage;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** Public "/" page: explains the app and leads to sign up / log in. Needs no backend or token. */
public class LandingPageTest extends BaseTest {

    private LandingPage loggedOut() {
        LandingPage page = new LandingPage(getDriver());
        page.load();
        ((JavascriptExecutor) getDriver()).executeScript("localStorage.clear();");
        return page.load();
    }

    @Test
    public void verifyAllSectionsAreShown() {
        LandingPage page = loggedOut();
        Assert.assertTrue(page.getHeroText().contains("Compatibility keeps you together"), page.getHeroText());
        for (String id : new String[] {"why-fade", "how", "compare", "why", "faq", "final-cta"}) {
            Assert.assertTrue(page.hasSection(id), "Missing section: " + id);
        }
        Assert.assertEquals(page.getStepCount(), 6, "How it works should list 6 steps");
    }

    @Test
    public void verifySignUpOpensFirstSignupQuestion() {
        LandingPage page = loggedOut();
        page.click("hero-signup");
        Assert.assertTrue(page.waitForUrl("/login?start=signup"), page.getCurrentUrl());
        // Step 1 of signup, not the old welcome screen
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h2")));
        Assert.assertTrue(getDriver().findElements(By.cssSelector("[data-testid='login-hero-cta']")).isEmpty(),
                "Should skip the welcome screen and start signup");
    }

    @Test
    public void verifyLogInOpensPhoneStep() {
        LandingPage page = loggedOut();
        page.click("landing-signin");
        Assert.assertTrue(page.waitForUrl("/login?start=signin"), page.getCurrentUrl());
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='login-phone']")));
    }

    @Test
    public void verifyFaqOpensOneAnswerAtATime() {
        LandingPage page = loggedOut();
        Assert.assertTrue(page.getFaqQuestions().size() >= 6, "FAQ should have several questions");
        Assert.assertTrue(page.isFaqOpen(0), "First answer starts open");

        page.toggleFaq(2);
        Assert.assertTrue(page.isFaqOpen(2));
        Assert.assertFalse(page.isFaqOpen(0), "Opening one closes the other");
        Assert.assertEquals(page.getOpenAnswerCount(), 1);

        page.toggleFaq(2);
        Assert.assertEquals(page.getOpenAnswerCount(), 0, "Clicking an open question closes it");
    }

    @Test
    public void verifyLoggedInVisitorSeesDashboardButton() {
        setAuthToken(getDriver(), "any-token");
        LandingPage page = new LandingPage(getDriver()).load();
        Assert.assertTrue(page.isPresent("landing-dashboard"));
        Assert.assertFalse(page.isPresent("landing-signup"), "No Sign up button when already logged in");
    }

    @Test
    public void verifyLoginPageLinksBackToLanding() {
        loggedOut();
        getDriver().get(com.liveinlink.utils.ConfigEnum.valueOf(com.liveinlink.utils.ConfigEnum.BASE_URL) + "/login");
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='login-about-link']"))).click();
        Assert.assertTrue(new LandingPage(getDriver()).waitForUrl("/"), getDriver().getCurrentUrl());
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='landing-hero']")));
    }

    @Test
    public void verifyNoSidewaysScrollOnPhone() {
        Dimension original = getDriver().manage().window().getSize();
        try {
            getDriver().manage().window().setSize(new Dimension(390, 844));
            LandingPage page = loggedOut();
            Assert.assertFalse(page.hasHorizontalScroll(), "Landing page must fit a phone screen without sideways scroll");
        } finally {
            getDriver().manage().window().setSize(original);
        }
    }
}
