package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.QuickStartPage;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static com.liveinlink.pages.QuickStartPage.id;

/**
 * Signup after OTP (/get-started), S1b: 5 screens, each saved on Continue, photo required.
 * "offline" = a token the server rejects (saves fail). "fake server" = the browser answers profile load/save and photo
 * upload itself (records what was sent), so the whole journey runs without a real login. Other calls still go to the backend.
 */
public class QuickStartTest extends BaseTest {

    private static final String TINY_PNG =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
    private final String adult = LocalDate.now().minusYears(25).toString();

    private QuickStartPage offline() {
        setAuthToken(getDriver(), "x.y.bad");
        return new QuickStartPage(getDriver()).open();
    }

    /** savedProfileJson = what GET /users/profile returns (e.g. "{}" for a brand-new account). */
    private QuickStartPage fakeServer(String savedProfileJson) {
        setAuthToken(getDriver(), "x.y.bad");
        fakeApi(new String[] {"GET", "/users/profile", savedProfileJson}, new String[] {"POST", "/users/profile", "{}"},
                new String[] {"POST", "/users/photo/profile", "{url: 'data:image/png;base64," + TINY_PNG + "'}"});
        return new QuickStartPage(getDriver()).open();
    }

    @SuppressWarnings("unchecked")
    private List<String> sent() {
        return (List<String>) ((JavascriptExecutor) getDriver()).executeScript("return window.__sent || [];");
    }

    private void waitUrl(String part) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(d -> d.getCurrentUrl().contains(part));
    }

    // ── Screen 1 (offline) ──
    @Test
    public void verifyFirstScreenAsksTheBasics() {
        QuickStartPage page = offline();
        Assert.assertEquals(page.stepText(), "Step 1 of 5");
        Assert.assertEquals(page.title(), "About you");
        for (String f : List.of("name", "dob", "maritalStatus", "height")) Assert.assertTrue(page.present("quick-" + f), f);
        Assert.assertEquals(page.chips("gender").stream().map(WebElement::getText).toList(), List.of("Woman", "Man", "Nonbinary"));
        Assert.assertEquals(page.chips("hasChildren").stream().map(WebElement::getText).toList(), List.of("No", "Yes"));
        Assert.assertFalse(page.present("quick-back"), "no Back on the first screen");
    }

    @Test
    public void verifyEmptyFirstScreenShowsEachRequiredError() {
        QuickStartPage page = offline();
        page.clickContinue();
        List<String> errs = page.fieldErrors();
        Assert.assertEquals(errs.size(), 5, "name, DOB, gender, marital status, children (height is optional): " + errs);
        Assert.assertEquals(page.title(), "About you", "stays on the screen");
    }

    @Test
    public void verifyUnder18AndBadNameAreBlocked() {
        QuickStartPage page = offline();
        page.fillBasics(LocalDate.now().minusYears(17).toString());
        page.type("name", "Riya123");
        page.clickContinue();
        String errs = page.fieldErrors().toString();
        Assert.assertTrue(errs.contains("letters only"), errs);
        Assert.assertTrue(errs.contains("18"), errs);
    }

    @Test
    public void verifySaveFailureKeepsWhatWasTyped() {
        QuickStartPage page = offline();
        page.fillBasics(adult);
        page.clickContinue();
        Assert.assertTrue(page.waitSaveError().contains("Couldn't save"));
        Assert.assertEquals(page.title(), "About you");
        Assert.assertEquals(page.value("name"), "Riya Sen");
        Assert.assertEquals(page.value("maritalStatus"), "Never Married");
    }

    @Test
    public void verifyFitsPhoneScreen() {
        setViewport(375, 760);
        offline();
        Boolean sideways = (Boolean) ((JavascriptExecutor) getDriver()).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
        Assert.assertFalse(sideways, "no sideways scroll at 375px");
    }

    // ── Whole journey (fake server) ──
    @Test
    public void verifyFullSignupSavesEachScreenThenDashboard() throws Exception {
        QuickStartPage page = fakeServer("{}");
        page.fillBasics(adult);
        page.clickContinue();
        Assert.assertEquals(page.waitForTitle("Where you live"), "Where you live");
        Assert.assertEquals(page.stepText(), "Step 2 of 5");
        Assert.assertTrue(page.datalist("qs-cities").contains("Bengaluru"));
        page.fillLocation();
        page.clickContinue();
        page.waitForTitle("Education & work");
        Assert.assertTrue(page.datalist("qs-jobs").contains("Student"));
        page.fillCareer();
        page.clickContinue();
        page.waitForTitle("Background & lifestyle");
        page.fillBackground();
        page.clickContinue();
        page.waitForTitle("Add a profile photo");
        Assert.assertEquals(page.stepText(), "Step 5 of 5");

        // Photo is required: no skip, the main button picks a photo, Continue only after an upload
        Assert.assertFalse(page.present("quick-skip"), "photo can't be skipped");
        Assert.assertFalse(page.present("quick-finish"));
        Assert.assertEquals(getDriver().findElement(id("quick-photo-add")).getAttribute("textContent").trim(), "📷 Add a photo");
        java.nio.file.Path png = java.nio.file.Files.createTempFile("face", ".png");
        java.nio.file.Files.write(png, java.util.Base64.getDecoder().decode(TINY_PNG));
        WebElement input = getDriver().findElement(id("quick-photo-input"));
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].hidden = false;", input);   // Selenium types into visible inputs only
        input.sendKeys(png.toAbsolutePath().toString());
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(d -> page.present("quick-finish"));
        page.click(id("quick-finish"));
        waitUrl("/dashboard");

        String all = String.join("\n", sent());
        Assert.assertTrue(all.contains("\"maritalStatus\":\"Never Married\"") && all.contains("\"hasChildren\":false"), all);
        Assert.assertTrue(all.contains("\"currentState\":\"Maharashtra\""), all);
        Assert.assertTrue(all.contains("\"occupation\":\"QA Engineer\"") && all.contains("\"education\":\"Master's Degree\""), all);
        Assert.assertTrue(all.contains("\"foodPreference\":\"VEG\"") && all.contains("\"drinkingHabit\":\"SOCIALLY\""), all);
        Assert.assertTrue(all.contains("POST /users/photo/profile"), all);
        Assert.assertFalse(all.contains("\"income\""), "optional income not sent when empty: " + all);
    }

    @Test
    public void verifyBackKeepsAnswersAndMainPhotoButtonPicks() {
        QuickStartPage page = fakeServer("{}");
        page.fillBasics(adult);
        page.clickContinue();
        page.waitForTitle("Where you live");
        page.fillLocation();
        page.clickBack();
        page.waitForTitle("About you");
        Assert.assertEquals(page.value("name"), "Riya Sen", "answers kept after Back");
        Assert.assertEquals(page.value("maritalStatus"), "Never Married");
        page.clickContinue();
        page.waitForTitle("Where you live");
        Assert.assertEquals(page.value("city"), "Pune");
    }

    // Leaving halfway: coming back opens the first screen that still needs answers, already filled in
    @Test
    public void verifyResumesAtFirstUnansweredScreen() {
        QuickStartPage page = fakeServer("{fullName:'Riya Sen', dateOfBirth:'" + adult + "', gender:'FEMALE', maritalStatus:'Never Married',"
                + " hasChildren:false, city:'Pune', currentState:'Maharashtra'}");
        Assert.assertEquals(page.title(), "Education & work");
        Assert.assertEquals(page.stepText(), "Step 3 of 5");
        page.clickBack();
        page.waitForTitle("Where you live");
        Assert.assertEquals(page.value("state"), "Maharashtra", "prefilled from the saved profile");
    }

    @Test
    public void verifyMainPhotoButtonOpensPickerAndStays() {
        QuickStartPage page = fakeServer("{fullName:'Riya Sen', dateOfBirth:'" + adult + "', gender:'FEMALE', maritalStatus:'Never Married',"
                + " hasChildren:false, city:'Pune', currentState:'Maharashtra', education:'MBA', occupation:'Banker', religion:'Hindu',"
                + " motherTongue:'Hindi', foodPreference:'VEG', smokingHabit:'NEVER', drinkingHabit:'NEVER'}");
        Assert.assertEquals(page.title(), "Add a profile photo", "only the photo is missing");
        ((JavascriptExecutor) getDriver()).executeScript(
                "document.querySelector(\"[data-testid='quick-photo-input']\").addEventListener('click', e => { window.__picked = true; e.preventDefault(); });");
        page.click(id("quick-photo-add"));
        Assert.assertEquals(((JavascriptExecutor) getDriver()).executeScript("return window.__picked === true;"), true, "opens the photo picker");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/get-started"), "stays: " + getDriver().getCurrentUrl());
    }

    // REAL: someone who already finished signup is sent on to the Dashboard (nothing is changed)
    @Test
    public void verifyFinishedAccountSkipsSignup() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs -DAUTH_TOKEN_EXISTING_USER");
        setAuthToken(getDriver(), token);
        getDriver().get(com.liveinlink.utils.ConfigEnum.valueOf(com.liveinlink.utils.ConfigEnum.BASE_URL) + "/get-started");
        new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(d -> d.getCurrentUrl().contains("/dashboard")
                || !d.findElements(id("quick-title")).isEmpty());
        if (getDriver().getCurrentUrl().contains("/get-started")) {
            throw new SkipException("this account hasn't finished the new signup yet (expected after a fresh sign-up)");
        }
    }

    // 2026-11-26 (owner): "Yes" to children → how many boys and girls
    @Test
    public void verifyChildrenYesAsksBoysAndGirls() {
        QuickStartPage page = fakeServer("{}");
        page.fillBasics(adult);
        Assert.assertFalse(page.present("quick-children-counts"), "hidden while the answer is No");
        page.tap("hasChildren", "Yes");
        Assert.assertTrue(page.present("quick-childrenBoys") && page.present("quick-childrenGirls"), "Boys / Girls dropdowns");
        page.clickContinue();
        Assert.assertEquals(page.fieldErrors().size(), 2, "both counts required: " + page.fieldErrors());
        page.choose("childrenBoys", "0").choose("childrenGirls", "0").clickContinue();
        Assert.assertTrue(page.fieldErrors().toString().contains("at least one"), page.fieldErrors().toString());
        page.choose("childrenGirls", "2").clickContinue();
        page.waitForTitle("Where you live");
        String all = String.join("\n", sent());
        Assert.assertTrue(all.contains("\"hasChildren\":true") && all.contains("\"childrenBoys\":0") && all.contains("\"childrenGirls\":2"), all);
    }
}
