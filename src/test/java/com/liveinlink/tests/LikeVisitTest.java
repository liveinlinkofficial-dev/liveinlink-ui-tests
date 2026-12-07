package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;

/** Like button in the member profile popup. Real-member test needs -DAUTH_TOKEN_EXISTING_USER and undoes its like. */
public class LikeVisitTest extends BaseTest {

    private static final By LIKE = By.cssSelector("[data-testid='member-like']");
    private static final By NAME = By.cssSelector("[data-testid='member-profile-name']");

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private String base() { return ConfigEnum.valueOf(ConfigEnum.BASE_URL); }

    // The popup used to show invented match bars/answers for real people. If data can't load, it must say so instead.
    @Test
    public void verifyPopupNeverShowsInventedData() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(base() + "/members?profile=11111111-2222-3333-4444-555555555555");
        w().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='member-profile-unavailable']")));
        String text = getDriver().findElement(By.tagName("body")).getText();
        for (String fake : new String[]{"Lifestyle", "See Mapping", "Her Answers", "Interests & Hobbies", "Sneha"}) {
            Assert.assertFalse(text.contains(fake), "invented content in the popup: " + fake);
        }
    }

    @Test
    public void verifyRealLikeIsSavedAndSurvivesReload() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        setAuthToken(getDriver(), token);
        getDriver().get(base() + "/members/all");
        w().until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='all-members-card']"))).click();
        w().until(ExpectedConditions.visibilityOfElementLocated(NAME));
        String url = getDriver().getCurrentUrl();                     // ?profile=<id> keeps the popup open on reload
        boolean before = "true".equals(w().until(ExpectedConditions.elementToBeClickable(LIKE)).getAttribute("aria-pressed"));
        try {
            getDriver().findElement(LIKE).click();
            w().until(ExpectedConditions.attributeToBe(LIKE, "aria-pressed", String.valueOf(!before)));
            getDriver().get(url);
            w().until(ExpectedConditions.attributeToBe(LIKE, "aria-pressed", String.valueOf(!before)));   // came from the server
        } finally {
            if ("true".equals(getDriver().findElement(LIKE).getAttribute("aria-pressed")) != before) {
                getDriver().findElement(LIKE).click();                // put it back
                w().until(ExpectedConditions.attributeToBe(LIKE, "aria-pressed", String.valueOf(before)));
            }
        }
    }
}
