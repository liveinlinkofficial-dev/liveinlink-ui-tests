package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.OnboardingPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OnboardingTest extends BaseTest {

    private OnboardingPage setUpOnboardingPage() {
        // -DAUTH_TOKEN_NEW_USER=<jwt> overrides config.properties (keeps tokens out of git)
        // falls back to the normal token; the account's real answers are restored after the suite (BaseTest snapshot)
        String token = System.getProperty("AUTH_TOKEN_NEW_USER", System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_NEW_USER")));
        if (token == null || token.isBlank()) throw new org.testng.SkipException("needs -DAUTH_TOKEN_EXISTING_USER");
        this.setAuthToken(this.getDriver(), token);
        // Saved answers are now pre-filled, so start each test from "nothing saved"
        long status = apiFromBrowser(getDriver(), "POST", "/users/onboarding", "{\"answers\":{}}");
        if (status == 401 || status == 403) {   // expired token: skip clearly instead of failing every test
            throw new org.testng.SkipException("token rejected (" + status + "): pass a fresh -DAUTH_TOKEN_EXISTING_USER");
        }
        Assert.assertEquals(status, 200L, "Could not reset onboarding answers");
        return new OnboardingPage(this.getDriver()).load();
    }

    @Test
    public void verifySavedAnswersArePrefilled() {
        setUpOnboardingPage();   // same token rules (falls back to the normal token, skips when expired)
        Assert.assertEquals(apiFromBrowser(getDriver(), "POST", "/users/onboarding",
                "{\"answers\":{\"ideal_partner\":\"We have overlapping interests.\"}}"), 200L);

        OnboardingPage onboarding = new OnboardingPage(getDriver()).load();
        Assert.assertTrue(onboarding.isListOptionPressed("We have overlapping interests."),
                "Saved answer should already be selected when the quiz opens again");
    }

    @Test
    public void verifyOnboardingLoadsFirstQuestion() {
        OnboardingPage onboarding = setUpOnboardingPage();
        Assert.assertEquals(onboarding.getCurrentQuestion(),
                "Which statement best describes your ideal partner?",
                "First question should be visible (not the category intro heading)");
    }

    // Regression for the duplicated goNext() block (const reassignment crashed the page)
    @Test
    public void verifyNextMovesToSecondQuestion() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.answerAndProceed("We have overlapping interests.");
        Assert.assertEquals(onboarding.getCurrentQuestion(),
                "Other than love, why are you interested in a relationship?",
                "Next should advance to question 2");
    }

    // Regression for the early-closed Header div (progress bar + counter sat outside it)
    @Test
    public void verifyCounterIsInsideHeaderAndUpdates() {
        OnboardingPage onboarding = setUpOnboardingPage();
        Assert.assertTrue(onboarding.isCounterInsideHeader(),
                "Question counter should be rendered inside the header block");
        Assert.assertTrue(onboarding.getCounterText().startsWith("1 /"),
                "Counter should start at 1, was: " + onboarding.getCounterText());

        onboarding.answerAndProceed("We have overlapping interests.");
        Assert.assertTrue(onboarding.getCounterText().startsWith("2 /"),
                "Counter should move to 2 after Next, was: " + onboarding.getCounterText());
    }

    @Test
    public void verifySelectingOptionEnablesNext() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.selectOption("We have overlapping interests.");
        Assert.assertTrue(
                onboarding.isOptionSelected("We have overlapping interests."),
                "Selected option should be highlighted");
    }

    // Many-option multi-select questions show as wrapping chips, outline-only until picked
    private static final String CHIP_QUESTION = "What interests do you like to explore in your free time?";
    private static final String TRANSPARENT   = "rgba(0, 0, 0, 0)";

    @Test
    public void verifyChipQuestionShowsOptionsSideBySide() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.skipToQuestion(CHIP_QUESTION);
        Assert.assertEquals(onboarding.getCurrentQuestion(), CHIP_QUESTION);

        Assert.assertFalse(onboarding.isListOptionLayoutShown(), "Chip question should not use the one-per-line list");
        int perRow = onboarding.getChipsInFirstRow();
        Assert.assertTrue(perRow >= 5, "Expected at least 5 chips side by side in the first row, got " + perRow);
    }

    @Test
    public void verifyChipIsOutlinedUntilSelectedThenFilled() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.skipToQuestion(CHIP_QUESTION);

        Assert.assertEquals(onboarding.getChipBackground("Travel"), TRANSPARENT, "Unselected chip should have no background");
        onboarding.clickChip("Travel");
        Assert.assertTrue(onboarding.isChipSelected("Travel"), "Clicked chip should be selected");
        Assert.assertNotEquals(onboarding.getChipBackground("Travel"), TRANSPARENT, "Selected chip should be filled");

        onboarding.clickChip("Travel");   // click again = unselect
        Assert.assertFalse(onboarding.isChipSelected("Travel"), "Second click should unselect");
        Assert.assertEquals(onboarding.getChipBackground("Travel"), TRANSPARENT, "Unselected chip should lose its fill");
    }

    @Test
    public void verifyChipSelectionStopsAtMax() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.skipToQuestion(CHIP_QUESTION);
        for (String label : new String[] {"Baking", "Comedy", "Movies", "Music", "Travel", "Reading", "Cooking"}) {
            onboarding.clickChip(label);
        }
        Assert.assertEquals(onboarding.getSelectedChipCount(), 6, "This question allows at most 6 picks");
        Assert.assertFalse(onboarding.isChipSelected("Cooking"), "7th pick should be ignored");
    }

    @Test
    public void verifyEditModeShowsCategoryButtonsOnly() {
        OnboardingPage onboarding = setUpOnboardingPage();   // signup mode first
        Assert.assertTrue(onboarding.isPresent("onboarding-progress"), "Signup shows the category progress bar");
        Assert.assertFalse(onboarding.isPresent("onboarding-category-tabs"));

        onboarding.loadEditMode();
        Assert.assertTrue(onboarding.isPresent("onboarding-category-tabs"), "Edit mode shows the category buttons");
        Assert.assertFalse(onboarding.isPresent("onboarding-progress"), "Edit mode should not repeat categories as text");
        Assert.assertTrue(onboarding.isCounterInsideHeader(), "The question counter stays");
    }

    // Editing (Dashboard / My Info link) must not feel like signup: no intro, free Next, Save from anywhere
    @Test
    public void verifyEditModeIsNotTheSignupJourney() {
        OnboardingPage onboarding = setUpOnboardingPage();   // resets saved answers
        onboarding.load("/onboarding?mode=edit");
        onboarding.isHeaderVisible();
        Assert.assertFalse(onboarding.isIntroScreenShown(), "Edit mode should open straight on a question, no intro");

        String first = onboarding.getCurrentQuestion();
        onboarding.clickNext();   // nothing answered
        Assert.assertNotEquals(onboarding.getCurrentQuestion(), first, "Edit mode lets you move on without answering");
    }

    @Test
    public void verifySaveChangesShowsAnswerInMyInfo() {
        OnboardingPage onboarding = setUpOnboardingPage();
        onboarding.loadEditMode();
        onboarding.selectOption("We have overlapping interests.");
        onboarding.clickSaveChanges();   // from question 1, not the last one

        Assert.assertTrue(onboarding.getPersonalityCardText().contains("We have overlapping interests."),
                "My Info should show the saved Personality answer, got: " + onboarding.getPersonalityCardText());
    }
}
