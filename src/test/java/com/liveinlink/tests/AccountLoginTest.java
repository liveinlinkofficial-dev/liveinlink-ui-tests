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

/** #20 My Account: no hardcoded phone/email, no fake password; real values when logged in. */
public class AccountLoginTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    @Test
    public void verifyNoHardcodedValuesOrPassword() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/profile-hub?tab=myaccount");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("account-login")));
        String html = getDriver().getPageSource();
        Assert.assertFalse(html.contains("azad@example.com"), "old hardcoded email");
        Assert.assertFalse(html.contains("+91 9999999999"), "old hardcoded phone");
        Assert.assertTrue(getDriver().findElements(By.cssSelector("input[type='password']")).isEmpty(), "OTP login: no password field");
        Assert.assertFalse(getDriver().findElement(id("account-email-save")).isEnabled(), "Save disabled until the email is edited");
    }

    @Test
    public void verifyRealPhoneShown() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/profile-hub?tab=myaccount");
        w().until(d -> d.findElement(id("account-phone")).getAttribute("value").startsWith("+"));
    }
}
