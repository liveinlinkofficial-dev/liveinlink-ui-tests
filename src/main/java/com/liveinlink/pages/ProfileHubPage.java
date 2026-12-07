package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import com.liveinlink.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page object for /profile-hub (My Profile tab).
 * Inline-editable cards are located by data-testid, e.g. "about-me-edit", "about-me-textarea".
 */
public class ProfileHubPage extends BasePage {

    public static final String ABOUT_ME          = "about-me";
    public static final String VISIBLE_TO_OTHERS = "visible-to-others";

    public ProfileHubPage(WebDriver driver) {
        super(driver);
    }

    public ProfileHubPage loadMyProfileTab() {
        load("/profile-hub?tab=myprofile");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId(ABOUT_ME)));
        return this;
    }

    private static By byTestId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    public void clickEdit(String card) {
        click(byTestId(card + "-edit"));
    }

    public boolean isEditorOpen(String card) {
        return isDisplayed(byTestId(card + "-textarea"));
    }

    public boolean isEditorClosed(String card) {
        return WaitUtils.getInstance(driver)
                .invisibilityOfElementLocated(byTestId(card + "-textarea"), timeOut);
    }

    public boolean isEditButtonVisible(String card) {
        return !driver.findElements(byTestId(card + "-edit")).isEmpty();
    }

    /** Replaces the whole textarea content. Uses select-all + delete because
     *  WebElement.clear() does not fire React's onChange on controlled inputs. */
    public void replaceEditorText(String card, String text) {
        WebElement area = wait.until(
                ExpectedConditions.visibilityOfElementLocated(byTestId(card + "-textarea")));
        Keys modifier = System.getProperty("os.name").toLowerCase().contains("mac")
                ? Keys.COMMAND : Keys.CONTROL;
        area.sendKeys(Keys.chord(modifier, "a"), Keys.DELETE);
        area.sendKeys(text);
    }

    /** Types at the cursor, which the app places at the end of the existing text. */
    public void appendEditorText(String card, String text) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId(card + "-textarea")))
                .sendKeys(text);
    }

    public void clickSave(String card) {
        click(byTestId(card + "-save"));
    }

    public void clickCancel(String card) {
        click(byTestId(card + "-cancel"));
    }

    /** Card text, or "" when the card shows its "Not filled yet" placeholder. */
    public String getCardText(String card) {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(byTestId(card + "-text")),
                ExpectedConditions.visibilityOfElementLocated(byTestId(card + "-empty"))));
        var text = driver.findElements(byTestId(card + "-text"));
        return text.isEmpty() ? "" : text.get(0).getText().trim();
    }

    /** Opens the My Profile tab without waiting for data (for error-state tests). */
    public ProfileHubPage openMyProfileTabRaw() {
        load("/profile-hub?tab=myprofile");
        waitForPageLoad();
        return this;
    }

    public String getLoadErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("profile-load-error")))
                .getText().trim();
    }

    // ── My Account tab: privacy toggles (role="switch", aria-checked) ──────
    public ProfileHubPage loadMyAccountTab() {
        load("/profile-hub?tab=myaccount");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("privacy-showOnline")));
        return this;
    }

    public boolean isPrivacyToggleOn(String key) {
        return "true".equals(wait.until(ExpectedConditions
                .visibilityOfElementLocated(byTestId("privacy-" + key))).getAttribute("aria-checked"));
    }

    public void clickPrivacyToggle(String key) {
        click(byTestId("privacy-" + key));
    }

    // ── My Account: Delete account (confirmation modal) ────────────────────
    public void openDeleteAccount() {
        click(byTestId("delete-account-open"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("delete-account-modal")));
    }

    public boolean isDeleteModalOpen() {
        return !driver.findElements(byTestId("delete-account-modal")).isEmpty();
    }

    public void typeDeleteConfirmation(String text) {
        org.openqa.selenium.WebElement in = driver.findElement(byTestId("delete-account-input"));
        in.sendKeys(org.openqa.selenium.Keys.chord(
                System.getProperty("os.name").toLowerCase().contains("mac") ? org.openqa.selenium.Keys.COMMAND
                        : org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
        in.sendKeys(text);
    }

    public boolean isDeleteConfirmEnabled() {
        return driver.findElement(byTestId("delete-account-confirm")).isEnabled();
    }

    public void clickDeleteConfirm() { click(byTestId("delete-account-confirm")); }
    public void clickDeleteCancel()  { click(byTestId("delete-account-cancel")); }

    public void pressEscape() {
        driver.findElement(byTestId("delete-account-input")).sendKeys(org.openqa.selenium.Keys.ESCAPE);
    }

    public void waitForDeleteModalClosed() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(byTestId("delete-account-modal")));
    }

    public String waitForDeleteError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("delete-account-error"))).getText().trim();
    }

    // ── Tabs: URL ?tab=... must follow the selected tab ────────────────────
    public ProfileHubPage open(String query) {
        load("/profile-hub" + query);
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("tab-myinfo")));
        return this;
    }

    /** Tab ids in on-screen order, e.g. [myprofile, myinfo, myaccount, preferences]. */
    public java.util.List<String> getTabOrder() {
        return driver.findElements(By.cssSelector("[role='tab'][data-testid^='tab-']")).stream()
                .map(el -> el.getAttribute("data-testid").substring("tab-".length()))
                .toList();
    }

    public void clickTab(String tabId) {
        click(byTestId("tab-" + tabId));
    }

    public boolean isTabSelected(String tabId) {
        return wait.until(ExpectedConditions.attributeToBe(byTestId("tab-" + tabId), "aria-selected", "true"));
    }

    public boolean waitForUrlPath(String path) {
        return wait.until(ExpectedConditions.urlContains(path));
    }

    public boolean waitForUrlTab(String tabId) {
        return wait.until(ExpectedConditions.urlContains("tab=" + tabId));
    }

    // "← Dashboard" in the top bar must look like a button (visible border), not plain text
    public boolean isBackToDashboardStyledAsButton() {
        var btn = wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("profilehub-back-dashboard")));
        return !"none".equals(btn.getCssValue("border-top-style"))
                && !"0px".equals(btn.getCssValue("border-top-width"));
    }

    public void clickBackToDashboard() {
        click(byTestId("profilehub-back-dashboard"));
    }

    /** True once the profile <img> has finished loading real pixels (a 403 leaves naturalWidth = 0). */
    public boolean isProfilePhotoLoaded() {
        By photo = byTestId("profile-photo");
        if (driver.findElements(photo).isEmpty()) return false;
        try {
            return wait.until(d -> (Boolean) ((org.openqa.selenium.JavascriptExecutor) d).executeScript(
                    "const i = arguments[0]; return i.complete && i.naturalWidth > 0;", d.findElement(photo)));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasProfilePhotoElement() {
        return !driver.findElements(byTestId("profile-photo")).isEmpty();
    }

    public void browserBack()    { driver.navigate().back(); }
    public void browserForward() { driver.navigate().forward(); }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
