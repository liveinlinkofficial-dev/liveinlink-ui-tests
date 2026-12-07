package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ProfileSetupPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * ProfileHub → Edit (Basic Information / Location) opens /profile-setup?mode=edit&tab=...
 * The form must be pre-filled with saved data, and Save must persist it.
 * Needs a REAL token: -DAUTH_TOKEN_EXISTING_USER=<jwt>. Writes to that user's profile.
 */
public class ProfileSetupEditTest extends BaseTest {

    private ProfileSetupPage loggedIn() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new ProfileSetupPage(getDriver());
    }

    @Test
    public void verifyBasicInfoIsPrefilledAfterSave() {
        String name = "Azad Pratap Singh " + uniqueWord();

        ProfileSetupPage page = loggedIn().loadEdit("basic");
        String original = page.getFullName();
        try {
            page.setFullName(name);
            page.saveAndWaitForProfileHub();
            page.loadEdit("basic");
            Assert.assertEquals(page.getFullName(), name, "Full name should be pre-filled with the saved value");
        } finally {   // restore the real name on the owner's account
            apiFromBrowser(getDriver(), "POST", "/users/profile", "{\"fullName\":\"" + original.replace("\"", "") + "\"}");
        }
    }

    @Test
    public void verifyLocationIsPrefilledAfterSave() {
        String city = "Delhi " + uniqueWord();

        ProfileSetupPage page = loggedIn().loadEdit("location");
        String original = page.getCurrentCity();
        try {
            page.setCurrentCity(city);
            page.saveAndWaitForProfileHub();
            page.loadEdit("location");
            Assert.assertEquals(page.getCurrentCity(), city, "Current city should be pre-filled with the saved value");
        } finally {
            apiFromBrowser(getDriver(), "POST", "/users/profile", "{\"city\":\"" + original.replace("\"", "") + "\"}");
        }
    }

    // Edit mode had the step names twice (buttons + progress-bar text); keep only the buttons
    @Test
    public void verifyEditModeShowsStepButtonsOnly() {
        ProfileSetupPage page = loggedIn().loadEdit("basic");
        Assert.assertTrue(page.isPresent("profile-setup-step-nav"), "Edit mode should show the step buttons");
        Assert.assertFalse(page.isPresent("profile-setup-progress"), "Edit mode should not repeat the steps as text");
    }

    @Test
    public void verifySignupStillShowsProgressBar() {
        ProfileSetupPage page = loggedIn().loadSignup();
        Assert.assertTrue(page.isPresent("profile-setup-progress"), "Signup flow keeps the step progress bar");
        Assert.assertFalse(page.isPresent("profile-setup-step-nav"), "Step buttons are for edit mode only");
    }

    @Test
    public void verifyFamilyStepComesJustBeforePhotoVerification() {
        java.util.List<String> steps = loggedIn().loadSignup().getStepLabels();
        int family = steps.indexOf("Family");
        Assert.assertTrue(family >= 0, "Signup should have a Family step: " + steps);
        Assert.assertEquals(steps.get(family + 1), "Verify Photo", "Family must come right before Verify Photo: " + steps);
        Assert.assertEquals(steps.get(family - 1), "About You", steps.toString());
    }

    @Test
    public void verifyFamilyTabOpensFamilyStepInEditMode() {
        ProfileSetupPage page = loggedIn().loadEdit("family");
        Assert.assertTrue(page.isPresent("profile-setup-family"), "?tab=family should open the Family step");
        Assert.assertTrue(page.getFamilyOptions(0).containsAll(java.util.List.of("Passed away", "Homemaker", "Retired",
                "Business / Self-employed")), "Father options: " + page.getFamilyOptions(0));
    }

    // "Of which married" appears only when there are siblings, and can't exceed the total
    @Test
    public void verifyMarriedSiblingsFollowSiblingCount() {
        ProfileSetupPage page = loggedIn().loadEdit("family");
        page.selectFamily(2, "0");                       // Brothers: 0
        int withoutMarried = page.getFamilySelectCount();
        page.selectFamily(2, "2");                       // Brothers: 2 → "married" dropdown appears at index 3
        Assert.assertEquals(page.getFamilySelectCount(), withoutMarried + 1, "Married brothers dropdown should appear");
        Assert.assertEquals(page.getFamilyOptions(3), java.util.List.of("0", "1", "2"), "Married can't exceed 2");

        page.selectFamily(3, "2");
        page.selectFamily(2, "1");                       // lower the total
        Assert.assertEquals(page.getFamilyValue(3), "1", "Married brothers should drop to the new total");
    }

    // ── 18+ only ────────────────────────────────────────────────────────
    // Names and cities must be letters only (server rule since 2026-11-24), so the unique part is letters too
    private static String uniqueWord() {
        long n = System.currentTimeMillis() % 11_881_376L;   // 26^5
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 5; i++) { b.append((char) ('a' + n % 26)); n /= 26; }
        return "Q" + b;
    }

    private static String yearsAgo(int years, int plusDays) {
        return java.time.LocalDate.now().minusYears(years).plusDays(plusDays).toString();
    }

    @org.testng.annotations.DataProvider(name = "dobs")
    public Object[][] dobs() {
        return new Object[][]{
                // dob,              Next enabled?, error contains
                {yearsAgo(18, 0),   true,  ""},                // 18th birthday today: allowed
                {yearsAgo(18, 1),   false, "at least 18"},     // one day short
                {yearsAgo(16, 0),   false, "at least 18"},
                {yearsAgo(0, 1),    false, "future"},          // tomorrow
                {yearsAgo(30, 0),   true,  ""},
        };
    }

    @Test(dataProvider = "dobs")
    public void verifySignupBlocksUnder18(String dob, boolean nextEnabled, String error) {
        ProfileSetupPage page = loggedIn().loadSignup();
        page.fillBasicInfoExceptDob("Age Check");
        page.setDob(dob);
        Assert.assertEquals(page.isSubmitEnabled(), nextEnabled, "Next enabled for DOB " + dob);
        if (error.isEmpty()) {
            Assert.assertEquals(page.getDobError(), "", "No error expected for " + dob);
        } else {
            Assert.assertTrue(page.getDobError().contains(error), dob + " -> '" + page.getDobError() + "'");
        }
    }

    @Test
    public void verifyDatePickerStopsAt18YearsAgo() {
        ProfileSetupPage page = loggedIn().loadSignup();
        Assert.assertEquals(page.getDobMax(), yearsAgo(18, 0), "Calendar should not offer dates after the 18th birthday");
    }

    // Edit mode allows free navigation, so Save itself must refuse an under-18 DOB (and not call the API)
    @Test
    public void verifyEditModeSaveRefusesUnder18() {
        ProfileSetupPage page = loggedIn().loadEdit("basic");
        page.setDob(yearsAgo(17, 0));
        page.clickSubmit();
        Assert.assertTrue(page.getSaveError().contains("at least 18"), "Save error: " + page.getSaveError());
        Assert.assertTrue(page.getCurrentUrl().contains("/profile-setup"), "Must stay on the form, was " + page.getCurrentUrl());
    }
}
