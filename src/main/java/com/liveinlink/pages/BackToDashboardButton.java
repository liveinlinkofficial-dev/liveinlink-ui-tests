package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Shared "← Dashboard" top-bar button (components/BackToDashboard.jsx), used on several pages. */
public class BackToDashboardButton extends BasePage {

    private final By button;

    public BackToDashboardButton(WebDriver driver, String testId) {
        super(driver);
        this.button = By.cssSelector("[data-testid='" + testId + "']");
    }

    public BackToDashboardButton open(String path) {
        load(path);
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(button));
        return this;
    }

    private WebElement el() {
        return driver.findElement(button);
    }

    /** Looks like a button: visible border and a filled (non-transparent) background. */
    public boolean isHighlighted() {
        WebElement b = el();
        String bg = b.getCssValue("background-color");
        return !"none".equals(b.getCssValue("border-top-style"))
                && !"0px".equals(b.getCssValue("border-top-width"))
                && !bg.equals("rgba(0, 0, 0, 0)") && !bg.equals("transparent");
    }

    public String describe() {
        WebElement b = el();
        return "border=" + b.getCssValue("border-top-style") + " " + b.getCssValue("border-top-width")
                + ", background=" + b.getCssValue("background-color");
    }

    /** True if this button sits directly below the element (same right edge area, lower on the page). */
    public boolean isBelow(String otherTestId) {
        var other = driver.findElement(By.cssSelector("[data-testid='" + otherTestId + "']")).getRect();
        var me = el().getRect();
        return me.getY() >= other.getY() + other.getHeight()
                && Math.abs((me.getX() + me.getWidth()) - (other.getX() + other.getWidth())) <= 4;
    }

    public void click() {
        click(button);
    }

    public boolean waitForDashboard() {
        try {
            return wait.until(ExpectedConditions.urlContains("/dashboard"));
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
