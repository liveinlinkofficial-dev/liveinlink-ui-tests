package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/** #23: unknown URLs land on the landing page; reworked pages still render. */
public class RoutingTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }

    @DataProvider(name = "unknown")
    public Object[][] unknown() { return new Object[][]{{"/does-not-exist"}, {"/members/oops/x"}, {"/dashbord"}}; }

    @Test(dataProvider = "unknown")
    public void verifyUnknownUrlGoesToLanding(String path) {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        w().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='landing-hero']")));
        Assert.assertTrue(getDriver().getCurrentUrl().endsWith("/"), getDriver().getCurrentUrl());
    }

    // These two pages had code moved around for lint (#23); they must still render (not a blank screen)
    @DataProvider(name = "moved")
    public Object[][] moved() { return new Object[][]{{"/live-verification"}, {"/call/11111111-2222-3333-4444-555555555555"}}; }

    @Test(dataProvider = "moved")
    public void verifyReworkedPagesStillRender(String path) {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        w().until(d -> d.findElement(By.tagName("body")).getText().trim().length() > 20);
        Assert.assertTrue(getDriver().findElements(By.cssSelector("#root > *")).size() > 0, path + " rendered nothing");
    }
}
