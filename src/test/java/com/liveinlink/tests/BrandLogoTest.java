package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/** Every page header uses the shared BrandLogo: gradient + glow, not plain gold text. */
public class BrandLogoTest extends BaseTest {

    @DataProvider(name = "pagesWithLogo")
    public Object[][] pagesWithLogo() {
        // Pages render their header without backend data, so any token in localStorage is enough
        return new Object[][] { {"/login"}, {"/members"}, {"/pricing"}, {"/dashboard"}, {"/discover"} };
    }

    @Test(dataProvider = "pagesWithLogo")
    public void verifyLogoIsHighlighted(String path) {
        setAuthToken(getDriver(), "header-only-check");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        WebElement text = new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='brand-logo-text']")));

        Assert.assertEquals(text.getAttribute("textContent").trim(), "LiveInLink", path);
        Assert.assertTrue(text.getCssValue("background-image").contains("linear-gradient"),
                path + ": logo text should use the gradient, got " + text.getCssValue("background-image"));
        Assert.assertTrue(text.getCssValue("filter").contains("drop-shadow"),
                path + ": logo should glow, got filter " + text.getCssValue("filter"));
    }

    // Quiz header: logo sits in the middle of the page (was pushed to the left by space-between)
    @Test
    public void verifyLogoIsCentredOnCompatibilityQuiz() {
        setAuthToken(getDriver(), "header-only-check");   // no saved answers → category screen
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/compatibility-quiz");
        WebElement logo = new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-testid='quiz-top-bar'] [data-testid='brand-logo']")));

        long pageWidth = (Long) ((org.openqa.selenium.JavascriptExecutor) getDriver())
                .executeScript("return document.documentElement.clientWidth;");
        double logoCentre = logo.getRect().getX() + logo.getRect().getWidth() / 2.0;
        Assert.assertTrue(Math.abs(logoCentre - pageWidth / 2.0) <= 4,
                "Logo centre " + logoCentre + "px should be at page centre " + pageWidth / 2.0 + "px");
    }

    // Every signup screen shows the logo at the top of its card
    @DataProvider(name = "signupScreens")
    public Object[][] signupScreens() {
        return new Object[][] {
                {"/login?start=signup"}, {"/get-started"}, {"/onboarding"}, {"/profile-setup"}, {"/consent"}, {"/live-verification"} };
    }

    @Test(dataProvider = "signupScreens")
    public void verifySignupCardShowsLogoOnTop(String path) {
        setAuthToken(getDriver(), "header-only-check");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        WebElement brand = new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='card-brand']")));
        Assert.assertEquals(brand.findElement(By.cssSelector("[data-testid='brand-logo-text']"))
                .getAttribute("textContent").trim(), "LiveInLink", path);

        // "On top": no heading of the card sits above the logo
        int logoTop = brand.getRect().getY();
        for (WebElement h : getDriver().findElements(By.cssSelector("h1, h2"))) {
            if (h.isDisplayed()) {
                Assert.assertTrue(h.getRect().getY() > logoTop, path + ": heading '" + h.getText() + "' is above the logo");
            }
        }
    }
}
