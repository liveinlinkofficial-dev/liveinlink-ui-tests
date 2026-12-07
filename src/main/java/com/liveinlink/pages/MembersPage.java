package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** /members and the "Discover More Members" page /members/all (GET /users/browse, best match first). */
public class MembersPage extends BasePage {

    private static final By DISCOVER_MORE = byTestId("discover-more-members");
    private static final By CARD          = byTestId("all-members-card");
    private static final By SUMMARY       = byTestId("all-members-summary");
    private static final By PAGE_NUMBER   = byTestId("page-number");
    private static final By CURRENT_PAGE  = By.cssSelector("[data-testid='page-number'][aria-current='page']");
    private static final By PROFILE_NAME  = byTestId("member-profile-name");

    private static By byTestId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    public MembersPage(WebDriver driver) {
        super(driver);
    }

    public MembersPage load() {
        load("/members");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(DISCOVER_MORE));
        return this;
    }

    /** Opens /members/all and waits for page 1. */
    public void clickDiscoverMore() {
        click(DISCOVER_MORE);
        wait.until(ExpectedConditions.urlContains("/members/all"));
        waitForPage(1);
    }

    public boolean pageTextContains(String text) {
        return driver.findElement(By.tagName("body")).getText().contains(text);
    }

    // ─── Filters panel (top-right "Filters" on /members/all) ───
    public void openFilters() {
        click(byTestId("open-filters"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(byTestId("filters-panel")));
    }

    public String getFiltersPanelText() {
        return driver.findElement(byTestId("filters-panel")).getText();
    }

    public void toggleInterest(String label) {
        driver.findElements(byTestId("filter-interest")).stream()
                .filter(e -> e.getText().replace("✓", "").trim().equals(label))
                .findFirst().orElseThrow(() -> new AssertionError("No interest chip " + label)).click();
    }

    public void setSmoking(String value) {
        new org.openqa.selenium.support.ui.Select(driver.findElement(byTestId("filter-smoking"))).selectByValue(value);
    }

    public void clickSearch() {
        click(byTestId("filters-search"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(byTestId("filters-panel")));
        waitForPage(1);
    }

    /** Match % badges on the current page, top-left to bottom-right. */
    public List<Integer> getMatchScores() {
        return driver.findElements(byTestId("member-match-score")).stream()
                .map(e -> Integer.parseInt(e.getText().replace("%", "").trim())).toList();
    }

    /** Waits until page n is current and its cards are on screen. */
    public void waitForPage(int n) {
        wait.until(ExpectedConditions.textToBe(CURRENT_PAGE, String.valueOf(n)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CARD));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(SUMMARY, "page " + n + " of"));
    }

    public List<String> getCardNames() {
        return driver.findElements(CARD).stream()
                .map(c -> c.findElement(By.tagName("p")).getText().trim()).toList();
    }

    public int getCurrentPage() {
        return Integer.parseInt(driver.findElement(CURRENT_PAGE).getText().trim());
    }

    public List<Integer> getPageNumbers() {
        return driver.findElements(PAGE_NUMBER).stream().map(e -> Integer.parseInt(e.getText().trim())).toList();
    }

    /** Total pages, read from "N members · page X of Y". */
    public int getTotalPages() {
        String text = driver.findElement(SUMMARY).getText();
        return Integer.parseInt(text.substring(text.lastIndexOf("of") + 2).trim());
    }

    public boolean isPresent(String testId) {
        return !driver.findElements(byTestId(testId)).isEmpty();
    }

    public void clickPager(String testId) {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(byTestId(testId)));
        btn.click();
    }

    public void clickPageNumber(int n) {
        driver.findElements(PAGE_NUMBER).stream().filter(e -> e.getText().trim().equals(String.valueOf(n)))
                .findFirst().orElseThrow(() -> new AssertionError("No page button " + n)).click();
        waitForPage(n);
    }

    public void openCard(int index) {
        driver.findElements(CARD).get(index).click();
    }

    public String getOpenProfileName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PROFILE_NAME)).getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public void back() {
        driver.navigate().back();
    }

    /** True if the Featured page (/discover) shows any Messages button. */
    public boolean featuredPageHasMessagesButton() {
        load("/discover");
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h2")));
        return !driver.findElements(By.xpath("//button[contains(.,'Messages')]")).isEmpty();
    }
}
