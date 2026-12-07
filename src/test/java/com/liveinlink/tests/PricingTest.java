package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.PricingPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/** /pricing: "Do it later" lets the user skip choosing a plan and go to their own profile. */
public class PricingTest extends BaseTest {

    private PricingPage openPricingPage() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new PricingPage(getDriver()).load();
    }

    @Test
    public void verifyDoItLaterOpensMyProfile() {
        PricingPage pricing = openPricingPage();
        pricing.clickDoItLater();
        Assert.assertTrue(pricing.isOnMyProfile(),
                "Do it later should open /profile-hub?tab=myprofile, but URL was: " + pricing.getCurrentUrl());
    }
}
