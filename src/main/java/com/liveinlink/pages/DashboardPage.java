package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for /dashboard. */
public class DashboardPage extends BasePage {

    private static final By LOGOUT = By.cssSelector("[data-testid='dashboard-logout']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public DashboardPage load() {
        load("/dashboard");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT));
        return this;
    }

    public boolean isLogoutVisible() {
        return isDisplayed(LOGOUT);
    }

    public void clickLogout() {
        click(LOGOUT);
    }

    /** Clicks a sidebar item by its id, e.g. "profile" for My Profile. */
    public void clickNav(String navId) {
        click(By.cssSelector("[data-testid='nav-" + navId + "']"));
    }

    public boolean isProfileHubTabSelected(String tabId) {
        return wait.until(ExpectedConditions.attributeToBe(
                By.cssSelector("[data-testid='tab-" + tabId + "']"), "aria-selected", "true"));
    }

    public boolean waitForUrl(String path) {
        try {
            return wait.until(ExpectedConditions.urlContains(path));
        } catch (Exception e) {
            return false;
        }
    }

    /** Card name text ("Meera Joshi, 25") of the n-th card in a people section: visitor, new-joiner, online. */
    public String getPersonCardName(String section, int index) {
        By cards = By.cssSelector("[data-testid='dashboard-" + section + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(cards));
        return driver.findElements(cards).get(index).findElement(By.tagName("p")).getText().trim();
    }

    public void clickPersonCard(String section, int index) {
        By cards = By.cssSelector("[data-testid='dashboard-" + section + "']");
        wait.until(ExpectedConditions.elementToBeClickable(cards));
        driver.findElements(cards).get(index).click();
    }

    /** Name in the /members profile modal, or "" if the modal does not open. */
    public String getOpenProfileName() {
        By name = By.cssSelector("[data-testid='member-profile-name']");
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(name)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isProfileModalClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("[data-testid='member-profile-name']")));
    }

    public void goBack() {
        driver.navigate().back();
    }

    private static final By SIDEBAR_TOGGLE = By.cssSelector("[data-testid='sidebar-toggle']");

    public void clickSidebarToggle() {
        click(SIDEBAR_TOGGLE);
    }

    public String getSidebarToggleLabel() {
        return driver.findElement(SIDEBAR_TOGGLE).getAttribute("aria-label");
    }

    /** Right edge (px) of the sidebar toggle: moves left when the sidebar collapses (220px -> 68px). */
    public int getSidebarToggleRightEdge() {
        var r = driver.findElement(SIDEBAR_TOGGLE).getRect();
        return r.getX() + r.getWidth();
    }

    /** Waits for the width animation to settle: true once the toggle edge is left of {@code px}. */
    public boolean waitForSidebarToggleEdgeBelow(int px) {
        try {
            return wait.until(d -> getSidebarToggleRightEdge() < px);
        } catch (Exception e) {
            return false;
        }
    }

    public org.openqa.selenium.Dimension getSidebarToggleSize() {
        return driver.findElement(SIDEBAR_TOGGLE).getSize();
    }

    public void clickProfileSection(String id) {
        click(By.cssSelector("[data-testid='profile-section-" + id + "']"));
    }

    public String getLocalStorage(String key) {
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return window.localStorage.getItem(arguments[0]);", key);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ── Real data (2026-11-16) ─────────────────────────────────────────
    public String getStatValue(String key) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='dashboard-stat-" + key + "-value']"))).getText().trim();
    }

    public boolean isPresent(String testId) {
        return !driver.findElements(By.cssSelector("[data-testid='" + testId + "']")).isEmpty();
    }

    public int countCards(String section) {
        return driver.findElements(By.cssSelector("[data-testid='dashboard-" + section + "']")).size();
    }

    public String bodyText() { return driver.findElement(By.tagName("body")).getText(); }

    public String greeting() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='dashboard-greeting']"))).getText();
    }

    /** Waits until the "Loading…" placeholders are gone (all sources answered or failed). */
    public void waitForDataLoaded() {
        wait.until(d -> !d.findElement(By.tagName("body")).getText().contains("Loading"));
    }

    public java.util.List<String> imageSources() {
        return driver.findElements(By.tagName("img")).stream().map(e -> String.valueOf(e.getAttribute("src"))).toList();
    }

    public void openStat(String key) {
        click(By.cssSelector("[data-testid='dashboard-stat-" + key + "']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='stat-modal'][data-type='" + key + "']")));
    }

    public int statModalRows() {
        return driver.findElements(By.cssSelector("[data-testid='stat-modal-row']")).size();
    }
}
