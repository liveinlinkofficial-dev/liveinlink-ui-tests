package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Block / Report buttons + dialogs (components/SafetyActions.jsx), wherever they appear. */
public class SafetyPanel extends BasePage {

    public SafetyPanel(WebDriver driver) {
        super(driver);
    }

    static By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }

    public boolean isShown()           { return !driver.findElements(testId("safety-actions")).isEmpty(); }
    public void waitShown()            { wait.until(ExpectedConditions.visibilityOfElementLocated(testId("safety-actions"))); }

    public void openBlock()            { click(testId("safety-block"));  waitVisible("block-dialog"); }
    public void openReport()           { click(testId("safety-report")); waitVisible("report-dialog"); }
    public void confirmBlock()         { click(testId("block-confirm")); }
    public void cancelBlock()          { click(testId("block-cancel")); }
    public String blockDialogText()    { return driver.findElement(testId("block-dialog")).getText(); }
    public String waitBlockError()     { return waitVisible("block-error").getText().trim(); }
    public boolean isBlockDialogOpen() { return !driver.findElements(testId("block-dialog")).isEmpty(); }

    public List<String> reasonIds() {
        return driver.findElements(By.cssSelector("[data-testid^='report-reason-']")).stream()
                .map(e -> e.getAttribute("value")).toList();
    }
    public void chooseReason(String id)  { click(testId("report-reason-" + id)); }
    public boolean isSubmitEnabled()     { return driver.findElement(testId("report-submit")).isEnabled(); }
    public boolean isAlsoBlockTicked()   { return driver.findElement(testId("report-also-block")).isSelected(); }
    public void typeDetails(String text) { driver.findElement(testId("report-details")).sendKeys(text); }
    public String detailsValue()         { return driver.findElement(testId("report-details")).getAttribute("value"); }
    public String counterText()          { return driver.findElement(testId("report-counter")).getText().trim(); }
    public void submitReport()           { click(testId("report-submit")); }
    public void cancelReport()           { click(testId("report-cancel")); }
    public String waitReportError()      { return waitVisible("report-error").getText().trim(); }
    public boolean isReportDialogOpen()  { return !driver.findElements(testId("report-dialog")).isEmpty(); }
    public String waitDone()             { return waitVisible("safety-done").getText().trim(); }

    private WebElement waitVisible(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(testId(id)));
    }
}
