package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LoginPage;
import com.liveinlink.pages.OtpPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage setUpLoginPage() {
        return new LoginPage(this.getDriver()).load();
    }

    @Test
    public void verifyValidPhoneShowsOtpScreen() throws InterruptedException {
        LoginPage loginPage = setUpLoginPage();
        OtpPage otpPage = loginPage.submitPhoneNumber("+919999999999");
        Thread.sleep(5000);
        Assert.assertTrue(otpPage.isOtpInputDisplayed(),
                "OTP input should be visible. Login error shown: '" + loginPage.getLoginErrorText() + "'");
    }

    @Test
    public void verifyInvalidOtpShowsError() {
        LoginPage loginPage = setUpLoginPage();
        OtpPage otpPage = loginPage.submitPhoneNumber("+919999999999");
        otpPage.verifyOtp("000000");
        Assert.assertTrue(otpPage.isErrorDisplayed(), "Error should show for invalid OTP");
        Assert.assertEquals(otpPage.getErrorText(), "Incorrect OTP. Please try again.");
    }
}
