package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import com.liveinlink.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for /profile-setup in edit mode (?mode=edit&tab=basic|location|...). */
public class ProfileSetupPage extends BasePage {

    private static final By LOADING      = By.cssSelector("[data-testid='profile-setup-loading']");
    private static final By SUBMIT       = By.cssSelector("[data-testid='profile-setup-submit']");
    private static final By FULL_NAME    = By.cssSelector("input[placeholder='Your full name']");
    // Step 3: the first "City" input is the current city (permanent city appears only when toggled)
    private static final By CURRENT_CITY = By.cssSelector("input[placeholder='City']");

    public ProfileSetupPage(WebDriver driver) {
        super(driver);
    }

    /** Step names shown in the signup progress bar, in order. */
    public java.util.List<String> getStepLabels() {
        return driver.findElements(org.openqa.selenium.By.cssSelector("[data-testid='profile-setup-progress'] span"))
                // textContent = the label as written; getText() returns it CSS-uppercased ("FAMILY")
                .stream().map(e -> e.getAttribute("textContent").trim()).filter(t -> !t.isEmpty()).toList();
    }

    private org.openqa.selenium.WebElement familySelect(int index) {
        return driver.findElements(org.openqa.selenium.By.cssSelector("[data-testid='profile-setup-family'] select")).get(index);
    }

    /** Family step selects in order: 0 Father, 1 Mother, 2 Brothers, [3 Married brothers], ... */
    public void selectFamily(int index, String value) {
        new org.openqa.selenium.support.ui.Select(familySelect(index)).selectByValue(value);
    }

    public int getFamilySelectCount() {
        return driver.findElements(org.openqa.selenium.By.cssSelector("[data-testid='profile-setup-family'] select")).size();
    }

    public java.util.List<String> getFamilyOptions(int index) {
        return new org.openqa.selenium.support.ui.Select(familySelect(index)).getOptions().stream()
                .map(o -> o.getAttribute("value")).filter(v -> !v.isEmpty()).toList();
    }

    public String getFamilyValue(int index) {
        return familySelect(index).getAttribute("value");
    }

    public boolean isPresent(String testId) {
        return !driver.findElements(org.openqa.selenium.By.cssSelector("[data-testid='" + testId + "']")).isEmpty();
    }

    public ProfileSetupPage loadSignup() {
        load("/profile-setup");
        return waitForSavedData();
    }

    /** For pages opened by a click elsewhere: waits until saved data has loaded. */
    public ProfileSetupPage waitForSavedData() {
        waitForPageLoad();
        WaitUtils.getInstance(driver).invisibilityOfElementLocated(LOADING, timeOut);
        return this;
    }

    /** Opens the edit form on one tab and waits until saved data has loaded. */
    public ProfileSetupPage loadEdit(String tab) {
        load("/profile-setup?mode=edit&tab=" + tab);
        waitForPageLoad();
        WaitUtils.getInstance(driver).invisibilityOfElementLocated(LOADING, timeOut);
        return this;
    }

    public String getFullName()     { return valueOf(FULL_NAME); }
    public String getCurrentCity()  { return valueOf(CURRENT_CITY); }
    public void setFullName(String v)    { replace(FULL_NAME, v); }
    public void setCurrentCity(String v) { replace(CURRENT_CITY, v); }

    // ── Date of birth (18+ rule) ─────────────────────────────────────────
    private static final By DOB       = By.cssSelector("[data-testid='profile-setup-dob']");
    private static final By DOB_ERROR = By.cssSelector("[data-testid='profile-setup-dob-error']");
    private static final By SAVE_ERROR = By.cssSelector("[data-testid='profile-setup-error']");

    /** Sets a yyyy-mm-dd date. Date inputs ignore typed text in some locales, so set the value like React expects. */
    public void setDob(String isoDate) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(DOB));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(arguments[0], arguments[1]);" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", el, isoDate);
    }

    public String getDobMax() { return driver.findElement(DOB).getAttribute("max"); }

    /** Error under the DOB field, or "" when none is shown. */
    public String getDobError() {
        java.util.List<WebElement> e = driver.findElements(DOB_ERROR);
        return e.isEmpty() ? "" : e.get(0).getText().trim();
    }

    /** Fills every required Basic Info field except DOB (first real option in each dropdown). */
    public void fillBasicInfoExceptDob(String name) {
        setFullName(name);
        for (WebElement sel : driver.findElements(By.cssSelector("select"))) {
            new org.openqa.selenium.support.ui.Select(sel).selectByIndex(1);
        }
    }

    public boolean isSubmitEnabled() { return driver.findElement(SUBMIT).isEnabled(); }

    /** Clicks Next / Save without expecting navigation. */
    public void clickSubmit() { click(SUBMIT); }

    public String getCurrentUrl() { return driver.getCurrentUrl(); }

    public String getSaveError() {
        java.util.List<WebElement> e = driver.findElements(SAVE_ERROR);
        return e.isEmpty() ? "" : e.get(0).getText().trim();
    }

    /** Clicks "Save Changes ✓" and waits for the redirect back to ProfileHub. */
    public void saveAndWaitForProfileHub() {
        click(SUBMIT);
        wait.until(ExpectedConditions.urlContains("/profile-hub"));
    }

    private String valueOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getAttribute("value");
    }

    /** Select-all + delete: WebElement.clear() does not fire React's onChange. */
    private void replace(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        Keys modifier = System.getProperty("os.name").toLowerCase().contains("mac") ? Keys.COMMAND : Keys.CONTROL;
        el.sendKeys(Keys.chord(modifier, "a"), Keys.DELETE);
        el.sendKeys(text);
    }
}
