package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** /privacy and /terms (public pages). */
public class LegalPage extends BasePage {

    public LegalPage(WebDriver driver) {
        super(driver);
    }

    private static By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }

    public LegalPage open(String doc) {
        load("/" + doc);
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("legal-" + doc)));
        return this;
    }

    public String getTitle()        { return driver.findElement(By.cssSelector("main h1")).getText().trim(); }
    public String getVersionText()  { return driver.findElement(testId("legal-version")).getText().trim(); }
    public int getSectionCount()    { return driver.findElements(testId("legal-section")).size(); }
    public String getBodyText()     { return driver.findElement(By.tagName("main")).getText(); }
    public boolean hasContact()     { return !driver.findElements(testId("legal-contact")).isEmpty(); }

    public void clickOtherDoc()     { click(testId("legal-other")); }

    public void waitForDoc(String doc) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("legal-" + doc)));
    }

    public boolean hasHorizontalScroll() {
        return (Boolean) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
    }
}
