package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/** Page object for /discover-hub → Advanced Search tab (GET /users/search). */
public class DiscoverHubPage extends BasePage {

    private static final By ADVANCED_TAB = By.xpath("//button[contains(.,'Advanced Search')]");
    private static final By SUBMIT       = By.cssSelector("[data-testid='search-submit']");
    private static final By COUNT        = By.cssSelector("[data-testid='search-count']");
    private static final By ERROR        = By.cssSelector("[data-testid='search-error']");
    private static final By RESULT       = By.cssSelector("[data-testid='search-result']");

    public DiscoverHubPage(WebDriver driver) {
        super(driver);
    }

    public DiscoverHubPage openAdvancedSearch() {
        load("/discover-hub");
        waitForPageLoad();
        click(ADVANCED_TAB);
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUBMIT));
        return this;
    }

    private By filter(String id) {
        return By.cssSelector("[data-testid='search-filter-" + id + "']");
    }

    public void selectFilter(String id, String visibleText) {
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(filter(id))))
                .selectByVisibleText(visibleText);
    }

    public void typeFilter(String id, String text) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(filter(id)));
        input.sendKeys(text);
    }

    public void search() {
        click(SUBMIT);
    }

    /** Text like "23 members found" or the no-results message. */
    public String getCountText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(COUNT)).getText().trim();
    }

    public int getResultCount() {
        getCountText();
        return driver.findElements(RESULT).size();
    }

    public String getErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText().trim();
    }
}
