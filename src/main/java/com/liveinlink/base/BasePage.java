package com.liveinlink.base;

import com.liveinlink.utils.ConfigEnum;
import com.liveinlink.enums.LogLevelEnum;
import com.liveinlink.utils.ReportUtils;
import com.liveinlink.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static int timeOut =
            Integer.parseInt(ConfigEnum.valueOf(ConfigEnum.WAIT_TIMEOUT));

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeOut));
        PageFactory.initElements(driver, this); // ← initializes @FindBy elements
    }

    public void load(String url) {
        String fullUrl = ConfigEnum.valueOf(ConfigEnum.BASE_URL) + url;
        driver.get(fullUrl);
        ReportUtils.getInstance().reportStep(
                "Launched URL: " + fullUrl, LogLevelEnum.INFO);
    }

    public void waitForPageLoad() {
        WaitUtils.getInstance(driver).waitForPageReadyState();
    }

    public void waitForElement(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
    }

    public void waitForClickable(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public void click(WebElement element) {
        waitForClickable(element);
        element.click();
        ReportUtils.getInstance().reportStep(
                "Clicked on: " + element, LogLevelEnum.INFO);
    }

    public void type(WebElement element, String text) {
        waitForElement(element);
        element.clear();
        element.sendKeys(text);
        ReportUtils.getInstance().reportStep(
                "Typed: " + text, LogLevelEnum.INFO);
    }

    public String getText(WebElement element) {
        waitForElement(element);
        return element.getText();
    }

    public boolean isDisplayed(WebElement element) {
        try {
            waitForElement(element);
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Keep By-based methods for dynamic locators
    public void click(By locator) {
        WebElement el = wait.until(
                ExpectedConditions.elementToBeClickable(locator));
        el.click();
    }

    public boolean isDisplayed(By locator) {
        try {
            return wait.until(
                            ExpectedConditions.visibilityOfElementLocated(locator))
                    .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void isTabNameVisible(String expectedTitle) {
        String actualTitle = driver.getTitle();
        boolean flag = actualTitle.equalsIgnoreCase(expectedTitle);
        ReportUtils.getInstance().reportStep(
                flag
                        ? "Tab title matches: " + expectedTitle
                        : "Tab title mismatch — Expected: " + expectedTitle +
                          " | Actual: " + actualTitle,
                flag ? LogLevelEnum.PASS : LogLevelEnum.WARNING);
    }
}