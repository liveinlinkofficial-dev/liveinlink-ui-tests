package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** #43 moving-in checklist + conversation guide. */
public class MoveInTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    @Test
    public void verifyChecklistProgressSurvivesReload() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/move-in");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("movein-checklist")));
        Assert.assertEquals(getDriver().findElement(id("movein-progress")).getText(), "0%");
        getDriver().findElement(id("movein-agreement")).click();
        getDriver().findElement(id("movein-deposit")).click();
        Assert.assertEquals(getDriver().findElement(id("movein-progress")).getText(), "18%", "2 of 11");
        getDriver().navigate().refresh();
        w().until(ExpectedConditions.textToBe(id("movein-progress"), "18%"));
        Assert.assertTrue(getDriver().findElement(id("movein-agreement")).isSelected());
    }

    @Test
    public void verifyGuideCoversAll19Topics() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/move-in");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("movein-guide")));
        Assert.assertEquals(getDriver().findElements(id("movein-prompt")).size(), 19);
    }
}
