package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ProfileSetupPage;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/** #27: signup "I am / looking for / intent" answers are kept until login and then saved to the profile. */
public class SignupAnswersTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }

    private void clickText(String text) {
        w().until(ExpectedConditions.elementToBeClickable(By.xpath("//*[normalize-space(text())=\"" + text + "\"]"))).click();
    }

    private void chip(String testId, String label) {
        w().until(d -> d.findElements(By.cssSelector("[data-testid='" + testId + "']")).size() > 0);
        for (WebElement e : getDriver().findElements(By.cssSelector("[data-testid='" + testId + "']"))) {
            if (e.getText().trim().equals(label)) { e.click(); return; }
        }
        Assert.fail("No " + testId + " chip '" + label + "'");
    }

    @DataProvider(name = "answers")
    public Object[][] answers() {
        return new Object[][]{
                {"Man", "Woman", "{\"gender\":\"MALE\",\"lookingFor\":[\"FEMALE\"],\"datingExperience\":\"NEW\",\"relationshipIntent\":\"SERIOUS\"}"},
                {"Woman", "Woman", "{\"gender\":\"FEMALE\",\"lookingFor\":[\"FEMALE\"],\"datingExperience\":\"NEW\",\"relationshipIntent\":\"SERIOUS\"}"},
                {"Nonbinary", "Everyone", "{\"gender\":\"OTHER\",\"lookingFor\":[\"EVERYONE\"],\"datingExperience\":\"NEW\",\"relationshipIntent\":\"SERIOUS\"}"},
        };
    }

    @Test(dataProvider = "answers")
    public void verifySignupAnswersAreKeptForAfterLogin(String iAm, String lookingFor, String expectedJson) {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login?start=signup");
        clickText("I'm new to it");
        clickText("Serious");
        chip("signup-i-am", iAm);
        chip("signup-looking-for", lookingFor);
        w().until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='signup-step3-next']"))).click();
        w().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='login-phone']")));
        String saved = (String) ((JavascriptExecutor) getDriver()).executeScript("return sessionStorage.getItem('lil_signup');");
        Assert.assertEquals(saved, expectedJson);
    }

    @Test
    public void verifyEveryoneOptionAndNextNeedsBothAnswers() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login?start=signup");
        clickText("Once or twice");
        clickText("Serious");
        w().until(d -> d.findElements(By.cssSelector("[data-testid='signup-looking-for']")).size() == 4);
        waitForAnimations();
        List<String> options = getDriver().findElements(By.cssSelector("[data-testid='signup-looking-for']")).stream().map(WebElement::getText).toList();
        Assert.assertEquals(options, List.of("Woman", "Man", "Nonbinary", "Everyone"));
        WebElement next = getDriver().findElement(By.cssSelector("[data-testid='signup-step3-next']"));
        Assert.assertFalse(next.isEnabled(), "both answers required");
        chip("signup-i-am", "Man");
        Assert.assertFalse(next.isEnabled(), "still needs 'looking for'");
        chip("signup-looking-for", "Woman");
        Assert.assertTrue(next.isEnabled());
        Assert.assertEquals(getDriver().findElements(By.cssSelector("[data-testid='signup-looking-for'][aria-pressed='true']")).size(), 1, "one choice");
    }

    @Test
    public void verifyProfileEditHasLookingFor() {
        setAuthToken(getDriver(), "x.y.bad");
        ProfileSetupPage page = new ProfileSetupPage(getDriver()).loadEdit("basic");
        WebElement select = w().until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//label[contains(.,'Looking for')]/following-sibling::select")));
        List<String> opts = new Select(select).getOptions().stream().map(WebElement::getText).filter(t -> !t.contains("Who would")).toList();
        Assert.assertEquals(opts, List.of("Woman", "Man", "Nonbinary", "Everyone"));
    }

    // ── Back from the phone-number screen (bug 2026-11-26: after "Sign in", Back opened the signup questions) ──
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    private void backFromPhone() {
        w().until(ExpectedConditions.visibilityOfElementLocated(id("login-phone")));
        waitForAnimations();
        w().until(ExpectedConditions.elementToBeClickable(id("login-phone-back"))).click();
    }

    private void assertNoSignupQuestions() {
        waitForAnimations();
        Assert.assertTrue(getDriver().findElements(id("signup-i-am")).isEmpty(), "must not show I am / Looking for");
        Assert.assertTrue(getDriver().findElements(By.xpath("//*[normalize-space(text())='Serious']")).isEmpty(), "must not show Casual / Serious");
        Assert.assertTrue(getDriver().findElements(By.xpath("//*[normalize-space(text())=\"I'm new to it\"]")).isEmpty(), "must not show dating experience");
    }

    @Test
    public void verifyBackAfterLandingSignInReturnsToLanding() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/");
        w().until(ExpectedConditions.elementToBeClickable(id("landing-signin"))).click();
        backFromPhone();
        w().until(d -> d.getCurrentUrl().equals(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/"));
        assertNoSignupQuestions();
    }

    @Test
    public void verifyBackAfterSignInLinkReturnsToWelcome() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login");
        w().until(ExpectedConditions.elementToBeClickable(id("login-signin-link"))).click();
        backFromPhone();
        w().until(ExpectedConditions.visibilityOfElementLocated(id("login-hero-cta")));
        assertNoSignupQuestions();
    }

    @Test
    public void verifyBackAfterSignupQuestionsReturnsToLastQuestion() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login?start=signup");
        clickText("I'm new to it");
        clickText("Serious");
        chip("signup-i-am", "Man");
        chip("signup-looking-for", "Woman");
        w().until(ExpectedConditions.elementToBeClickable(id("signup-step3-next"))).click();
        backFromPhone();
        w().until(d -> !d.findElements(id("signup-i-am")).isEmpty());
        Assert.assertEquals(getDriver().findElements(By.cssSelector("[data-testid='signup-i-am'][aria-pressed='true']")).get(0).getText().trim(),
                "Man", "answer kept");
    }

    // Owner 2026-11-26: plain "Woman" / "Man", not "A woman" / "A man"
    @Test
    public void verifyGenderLabelsArePlain() {
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/login?start=signup");
        clickText("I'm new to it");
        clickText("Serious");
        w().until(d -> d.findElements(id("signup-i-am")).size() == 3);
        waitForAnimations();
        Assert.assertEquals(getDriver().findElements(id("signup-i-am")).stream().map(WebElement::getText).toList(),
                List.of("Woman", "Man", "Nonbinary"));
    }
}
