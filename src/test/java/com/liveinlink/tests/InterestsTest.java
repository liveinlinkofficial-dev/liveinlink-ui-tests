package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ProfileSetupPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/** #18 interests are picked in Profile → About you (saved as data, used for matching). */
public class InterestsTest extends BaseTest {

    @Test
    public void verifyInterestChipsToggle() {
        setAuthToken(getDriver(), "x.y.bad");
        new ProfileSetupPage(getDriver()).loadEdit("about");
        WebElement box = new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='profile-setup-interests']")));
        List<WebElement> chips = box.findElements(By.cssSelector("[data-testid='interest-chip']"));
        Assert.assertEquals(chips.stream().map(WebElement::getText).toList(),
                List.of("Music", "Travel", "Workout", "Reading", "Cooking", "Photography", "Hiking", "Dancing", "Gaming", "Art"));
        WebElement music = chips.get(0);
        Assert.assertEquals(music.getAttribute("aria-pressed"), "false");
        music.click();
        Assert.assertEquals(music.getAttribute("aria-pressed"), "true");
        music.click();
        Assert.assertEquals(music.getAttribute("aria-pressed"), "false", "click again to unselect");
    }
}
