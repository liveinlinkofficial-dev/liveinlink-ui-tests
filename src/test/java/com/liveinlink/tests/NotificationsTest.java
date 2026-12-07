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

/** #14 bell on the Dashboard. Live arrival needs two real accounts (yours + one that likes/messages you). */
public class NotificationsTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    @Test
    public void verifyBellOpensWithEmptyStateWhenNothingLoads() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("notif-bell"))).click();
        Assert.assertTrue(w().until(ExpectedConditions.visibilityOfElementLocated(id("notif-empty"))).getText().contains("Nothing yet"));
        Assert.assertTrue(getDriver().findElements(id("notif-badge")).isEmpty(), "no badge without unread notices");
    }

    // REAL: the second account likes you while your Dashboard is open → toast + badge, without reloading
    @Test
    public void verifyLikeArrivesLiveAsToastAndBadge() {
        String me = System.getProperty("AUTH_TOKEN_EXISTING_USER"), other = System.getProperty("AUTH_TOKEN_SECOND_USER");
        if (me == null || other == null || me.isBlank() || other.isBlank() || me.endsWith(".bad")) {
            throw new SkipException("needs -DAUTH_TOKEN_EXISTING_USER and -DAUTH_TOKEN_SECOND_USER");
        }
        String myId = userIdFromToken(me);
        setAuthToken(getDriver(), me);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/dashboard");
        w().until(ExpectedConditions.elementToBeClickable(id("notif-bell")));
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        String api = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        js.executeAsyncScript("const cb=arguments[arguments.length-1]; const h={Authorization:'Bearer '+arguments[1]};" +
                "fetch(arguments[0]+'/users/'+arguments[2]+'/like',{method:'DELETE',headers:h})" +
                ".then(()=>new Promise(r=>setTimeout(r,1500)))" +                       // let the bell's socket connect
                ".then(()=>fetch(arguments[0]+'/users/'+arguments[2]+'/like',{method:'POST',headers:h})).then(r=>cb(r.status));",
                api, other, myId);
        w().until(ExpectedConditions.visibilityOfElementLocated(id("notif-toast")));
        Assert.assertTrue(getDriver().findElement(id("notif-badge")).isDisplayed());
    }
}
