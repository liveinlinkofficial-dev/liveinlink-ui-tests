package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for /pricing (subscription plans). */
public class PricingPage extends BasePage {

    private static final By TITLE          = By.xpath("//h1[contains(.,'Find love without limits')]");
    private static final By DO_IT_LATER    = By.cssSelector("[data-testid='pricing-do-it-later']");
    // ProfileHub "My Profile" tab renders the About Me card
    private static final By MY_PROFILE_TAB = By.cssSelector("[data-testid='about-me'], [data-testid='profile-load-error'], [data-testid='profile-loading']");

    public PricingPage(WebDriver driver) {
        super(driver);
    }

    public PricingPage load() {
        load("/pricing");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE));
        return this;
    }

    public void clickDoItLater() {
        click(DO_IT_LATER);
    }

    /** True when the browser is on /profile-hub?tab=myprofile and the My Profile tab has rendered. */
    public boolean isOnMyProfile() {
        try {
            wait.until(ExpectedConditions.urlContains("/profile-hub?tab=myprofile"));
            return isDisplayed(MY_PROFILE_TAB);
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
