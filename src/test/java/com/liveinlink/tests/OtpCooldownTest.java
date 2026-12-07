package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LoginPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.Test;

/** #17 client side: a recent code for the same number blocks another SMS request before Firebase is called. */
public class OtpCooldownTest extends BaseTest {

    private void seedSends(long... secondsAgo) {
        StringBuilder arr = new StringBuilder("[");
        for (long s : secondsAgo) arr.append("Date.now()-").append(s * 1000).append(",");
        arr.append("]");
        ((JavascriptExecutor) getDriver()).executeScript(
                "localStorage.setItem('lil_otp_sends', JSON.stringify({'+919876543210': " + arr + "}));");
    }

    private String trySend() {
        LoginPage login = new LoginPage(getDriver()).load();
        login.enterPhoneNumber("+919876543210");
        login.acceptTerms();
        login.clickSendOtp();
        return login.getLoginErrorText();
    }

    @Test
    public void verifyResendWithinAMinuteIsBlocked() {
        new LoginPage(getDriver()).load();
        seedSends(20);
        String err = trySend();
        Assert.assertTrue(err.matches(".*wait \\d+s before requesting another code.*"), "Got: " + err);
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"), "stays on the phone screen");
    }

    @Test
    public void verifyFourthCodeIn15MinutesIsBlocked() {
        new LoginPage(getDriver()).load();
        seedSends(600, 400, 200);
        String err = trySend();
        Assert.assertTrue(err.contains("Too many codes requested"), "Got: " + err);
    }
}
