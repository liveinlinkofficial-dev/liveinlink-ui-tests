package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Login phone number: country code dropdown + digits-only number. These checks stop before
 * Firebase is called (validation runs first), so they need no backend, token or reCAPTCHA.
 */
public class PhoneCountryCodeTest extends BaseTest {

    private LoginPage open() {
        return new LoginPage(getDriver()).load();
    }

    @Test
    public void verifyIndiaIsDefaultAndNumberIsCombinedWithCode() {
        LoginPage login = open();
        Assert.assertEquals(login.getSelectedCountry(), "IN", "India (+91) should be preselected");

        login.enterPhoneNumber("98765 43210");
        Assert.assertEquals(login.getPreviewText(), "We'll text +919876543210");
    }

    @Test
    public void verifyNumberFieldKeepsOnlyDigits() {
        LoginPage login = open();
        login.enterPhoneNumber("98abc765");
        Assert.assertEquals(login.getPhoneValue(), "98765", "Letters must be dropped");
    }

    @Test
    public void verifyLengthIsCheckedForChosenCountry() {
        LoginPage login = open();
        login.selectCountry("AE");
        login.enterPhoneNumber("50123");
        login.acceptTerms();
        login.clickSendOtp();
        String error = login.getLoginErrorText();
        Assert.assertTrue(error.contains("9-digit") && error.contains("UAE (+971)"), "Got: " + error);
    }

    @Test
    public void verifyPastingInternationalNumberSwitchesCountry() {
        LoginPage login = open();
        login.pastePhone("+44 7700 900123");
        Assert.assertEquals(login.getSelectedCountry(), "GB", "Pasted +44 should select the United Kingdom");
        Assert.assertEquals(login.getPhoneValue(), "7700900123", "Only the national number stays in the field");
        Assert.assertEquals(login.getPreviewText(), "We'll text +447700900123");
    }

    @Test
    public void verifyCountryBoxShowsCodeOnlyAndStaysNarrow() {
        LoginPage login = open();
        Assert.assertEquals(login.getSelectedCountryText(), "🇮🇳 +91", "Box shows flag + code, no country name");
        Assert.assertTrue(login.getCountryBoxWidth() < login.getPhoneBoxWidth(),
                "Country box (" + login.getCountryBoxWidth() + "px) should be narrower than the number box ("
                        + login.getPhoneBoxWidth() + "px)");
    }
}
