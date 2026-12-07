package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Public landing page at "/": what LiveInLink is, how it works, FAQ, sign up / log in. */
public class LandingPage extends BasePage {

    private static By testId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    public LandingPage load() {
        load("/");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("landing-hero")));
        return this;
    }

    public boolean hasSection(String id) {
        return !driver.findElements(testId("landing-" + id)).isEmpty();
    }

    public String getHeroText() {
        return driver.findElement(testId("landing-hero")).getText();
    }

    public int getStepCount() {
        return driver.findElements(testId("landing-step")).size();
    }

    public void click(String id) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(testId(id)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        el.click();
    }

    public boolean isPresent(String id) {
        return !driver.findElements(testId(id)).isEmpty();
    }

    public List<WebElement> getFaqQuestions() {
        return driver.findElements(testId("faq-question"));
    }

    public void toggleFaq(int index) {
        WebElement q = getFaqQuestions().get(index);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", q);
        q.click();
    }

    public boolean isFaqOpen(int index) {
        return "true".equals(getFaqQuestions().get(index).getAttribute("aria-expanded"));
    }

    public int getOpenAnswerCount() {
        return driver.findElements(testId("faq-answer")).size();
    }

    public boolean waitForUrl(String part) {
        try {
            return wait.until(ExpectedConditions.urlContains(part));
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** True when the page is wider than the window (sideways scrolling). */
    public boolean hasHorizontalScroll() {
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
    }
}
