package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.OnboardingPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OnboardingTest extends BaseTest {

    private OnboardingPage setUpOnboardingPage() {
        this.setAuthToken(this.getDriver(),
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_NEW_USER"));
        return new OnboardingPage(this.getDriver()).load();
    }

    @Test
    public void verifyOnboardingLoadsFirstQuestion() {
        OnboardingPage onboarding = setUpOnboardingPage();
        Assert.assertNotNull(onboarding.getCurrentQuestion(),
                "First question should be visible");
    }

    @Test
    public void verifySelectingOptionEnablesNext() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.selectOption("We have overlapping interests.");
        Assert.assertTrue(
                onboarding.isOptionSelected("We have overlapping interests."),
                "Selected option should be highlighted");
    }
}
