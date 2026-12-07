package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Signup after OTP: /get-started — 5 screens (About you, Where you live, Education & work, Background & lifestyle, Photo). */
public class QuickStartPage extends BasePage {

    public QuickStartPage(WebDriver driver) { super(driver); }

    public static By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    public QuickStartPage open() {
        load("/get-started");
        wait.until(ExpectedConditions.visibilityOfElementLocated(id("quick-title")));
        return this;
    }

    // textContent, not getText(): the step label is uppercased by CSS
    public String stepText() { return driver.findElement(id("quick-step")).getAttribute("textContent").trim(); }
    public String title() { return driver.findElement(id("quick-title")).getAttribute("textContent").trim(); }

    public String waitForTitle(String expected) {
        wait.until(ExpectedConditions.textToBe(id("quick-title"), expected));
        return title();
    }

    public String value(String field) { return driver.findElement(id("quick-" + field)).getAttribute("value"); }

    public QuickStartPage type(String field, String v) {
        WebElement el = driver.findElement(id("quick-" + field));
        el.sendKeys(Keys.chord(Keys.COMMAND, "a"), Keys.BACK_SPACE);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(v);
        return this;
    }

    public QuickStartPage choose(String field, String visibleText) {
        new Select(driver.findElement(id("quick-" + field))).selectByVisibleText(visibleText);
        return this;
    }

    /** Chip groups (gender, children, diet, smoking, drinking) */
    public QuickStartPage tap(String field, String label) {
        chips(field).stream().filter(b -> b.getText().equals(label)).findFirst()
                .orElseThrow(() -> new AssertionError("no '" + label + "' chip in " + field)).click();
        return this;
    }

    public List<WebElement> chips(String field) { return driver.findElements(id("quick-" + field)); }

    /** Date inputs ignore sendKeys formats across locales, so set the value the way React sees a user change. */
    public QuickStartPage setDob(String isoDate) {
        ((JavascriptExecutor) driver).executeScript(
                "const s=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set;"
                        + "s.call(arguments[0],arguments[1]);arguments[0].dispatchEvent(new Event('input',{bubbles:true}));",
                driver.findElement(id("quick-dob")), isoDate);
        return this;
    }

    public void clickContinue() { click(id("quick-continue")); }
    public void clickBack() { click(id("quick-back")); }

    public List<String> fieldErrors() {
        return driver.findElements(id("quick-field-error")).stream().map(WebElement::getText).toList();
    }

    public String waitSaveError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(id("quick-error"))).getText();
    }

    public boolean present(String testId) { return !driver.findElements(id(testId)).isEmpty(); }

    public List<String> datalist(String listId) {
        return driver.findElements(By.cssSelector("#" + listId + " option")).stream().map(o -> o.getAttribute("value")).toList();
    }

    // ── Fill each screen with valid answers ──
    public void fillBasics(String isoDob) {
        type("name", "Riya Sen").setDob(isoDob);
        if (!chips("gender").isEmpty()) tap("gender", "Woman");
        choose("maritalStatus", "Never Married").tap("hasChildren", "No");
    }
    public void fillLocation() { type("city", "Pune").choose("state", "Maharashtra"); }
    public void fillCareer() { choose("education", "Master's Degree").type("occupation", "QA Engineer"); }
    public void fillBackground() {
        choose("religion", "Hindu").choose("motherTongue", "Marathi").tap("diet", "Vegetarian").tap("smoking", "Never").tap("drinking", "Socially");
    }
}
