package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;

/** #25 admin report review. Real admin test needs -DAUTH_TOKEN_ADMIN (an account with role ADMIN). */
public class AdminReportsTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    @Test
    public void verifyNonAdminSeesTeamOnlyMessage() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/admin/reports");
        Assert.assertTrue(w().until(ExpectedConditions.visibilityOfElementLocated(id("admin-error"))).getText().contains("team only"));
        Assert.assertTrue(getDriver().findElements(id("admin-report")).isEmpty());
    }

    @Test
    public void verifyDashboardHasNoAdminLinkForMembers() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/dashboard");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("nav-home")));
        Assert.assertTrue(getDriver().findElements(id("nav-admin")).isEmpty(), "only admins see Review reports");
    }

    @Test
    public void verifyAdminSeesQueueAndTabs() {
        String token = System.getProperty("AUTH_TOKEN_ADMIN");
        if (token == null || token.isBlank()) throw new SkipException("needs -DAUTH_TOKEN_ADMIN (account with role ADMIN)");
        setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("nav-admin"))).click();
        w().until(ExpectedConditions.urlContains("/admin/reports"));
        w().until(d -> !d.findElements(id("admin-report")).isEmpty() || !d.findElements(id("admin-empty")).isEmpty());
        getDriver().findElement(id("admin-tab-DISMISSED")).click();
        w().until(ExpectedConditions.attributeToBe(id("admin-tab-DISMISSED"), "aria-selected", "true"));
    }
}
