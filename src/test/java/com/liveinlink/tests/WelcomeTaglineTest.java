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

/** /login welcome screen: our own compatibility tagline (the borrowed "Get who gets you" is gone). */
public class WelcomeTaglineTest extends BaseTest {

    private WebElement openWelcome() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login");
        return new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='login-hero-title']")));
    }

    @Test
    public void verifyNewTaglineAndSubtitle() {
        WebElement title = openWelcome();
        String t = title.getText().replace("\n", " ");
        Assert.assertEquals(t, "Love is the spark. Compatibility is the home.");
        Assert.assertEquals(getDriver().findElement(By.cssSelector("[data-testid='login-hero-subtitle']")).getText(),
                "Find someone who fits your life, not just your feed.");
        Assert.assertEquals(getDriver().findElement(By.cssSelector("[data-testid='login-hero-cta']")).getText(),
                "Find my compatible match →");
        String body = getDriver().findElement(By.tagName("body")).getText().toLowerCase();
        Assert.assertFalse(body.contains("gets you"), "old borrowed tagline must be gone");
    }

    @DataProvider(name = "widths")
    public Object[][] widths() {
        return new Object[][]{{360}, {390}, {768}, {1280}};
    }

    // Longer headline than before: it must wrap, never overflow sideways, on phones through desktop
    @Test(dataProvider = "widths")
    public void verifyTaglineFitsScreen(int width) {
        setViewport(width, 800);
        WebElement title = openWelcome();
        waitForAnimations();                                  // the welcome screen slides in from the right
        Assert.assertEquals(((Number) ((JavascriptExecutor) getDriver()).executeScript("return innerWidth;")).intValue(), width,
                "viewport really is " + width + "px");
        Boolean overflow = (Boolean) ((JavascriptExecutor) getDriver()).executeScript(
                "const r = arguments[0].getBoundingClientRect();" +
                "return r.left < 0 || r.right > document.documentElement.clientWidth" +
                " || document.documentElement.scrollWidth > document.documentElement.clientWidth;", title);
        Assert.assertFalse(overflow, "headline overflows at " + width + "px");
    }

    @Test
    public void verifyCtaStartsSignup() {
        openWelcome();
        getDriver().findElement(By.cssSelector("[data-testid='login-hero-cta']")).click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-testid='login-hero-title']")));
        Assert.assertTrue(getDriver().findElement(By.tagName("h2")).getText().contains("online dating"),
                "CTA should open signup step 1");
    }

    // The headline must not crowd out the brand: logo fully visible without scrolling, headline smaller than before
    @DataProvider(name = "screens")
    public Object[][] screens() {
        return new Object[][]{{1366, 650}, {1280, 800}, {390, 640}, {360, 600}};
    }

    @Test(dataProvider = "screens")
    public void verifyLogoStaysVisibleAboveHeadline(int width, int height) {
        setViewport(width, height);
        WebElement title = openWelcome();
        waitForAnimations();
        WebElement logo = getDriver().findElement(By.cssSelector("[data-testid='brand-logo']"));
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> m = (java.util.Map<String, Object>) js.executeScript(
                "const l=arguments[0].getBoundingClientRect(), t=arguments[1].getBoundingClientRect(), cs=getComputedStyle(arguments[1]);" +
                "return {lTop:l.top, lBottom:l.bottom, tTop:t.top, tHeight:t.height, font:parseFloat(cs.fontSize), line:parseFloat(cs.lineHeight), vh:innerHeight};",
                logo, title);
        double lTop = ((Number) m.get("lTop")).doubleValue(), lBottom = ((Number) m.get("lBottom")).doubleValue();
        double tTop = ((Number) m.get("tTop")).doubleValue(), font = ((Number) m.get("font")).doubleValue();
        Assert.assertTrue(lTop >= 0 && lBottom <= ((Number) m.get("vh")).doubleValue(),
                "logo must be fully on screen at " + width + "x" + height + " (top=" + lTop + ")");
        Assert.assertTrue(lBottom <= tTop, "logo must sit above the headline, not under it");
        Assert.assertTrue(font <= 42, "headline font " + font + "px is too big (max 42px)");
        if (width >= 1280) {
            double lines = ((Number) m.get("tHeight")).doubleValue() / ((Number) m.get("line")).doubleValue();
            Assert.assertTrue(lines <= 2.2, "desktop headline should be 2 lines, was " + lines);
        }
    }
}
