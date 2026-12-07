package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;

/** #49: the profile popup uses the member's name, never "Her"/"She". (Source scan: utils/inclusiveCopy.test.js.) */
public class InclusiveCopyTest extends BaseTest {

    @Test
    public void verifyProfilePopupUsesNameNotPronoun() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/members");
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(15));
        w.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='members-card']"))).click();
        String name = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='member-profile-name']"))).getText().split("[ ,]")[0];
        w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='member-compat']")));
        String text = (String) ((JavascriptExecutor) getDriver()).executeScript(
                "return document.querySelector(\"[data-testid='member-profile-modal']\").textContent;");
        for (String bad : new String[]{"Her ", "She ", "His ", "He "}) Assert.assertFalse(text.contains(bad), "gendered copy: " + bad);
        if (!getDriver().findElements(By.cssSelector("[data-testid='member-compat-item'] b")).isEmpty()) {
            Assert.assertTrue(text.contains(name + ":"), "their answers are labelled with the first name");
        }
    }
}
