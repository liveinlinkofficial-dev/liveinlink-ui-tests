package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for /matches (members ranked by Compatibility Quiz answers). */
public class MatchesPage extends BasePage {

    private static final By CARD  = By.cssSelector("[data-testid='match-card']");
    private static final By ERROR = By.cssSelector("[data-testid='matches-error']");
    private static final By EMPTY = By.cssSelector("[data-testid='matches-empty']");

    public MatchesPage(WebDriver driver) {
        super(driver);
    }

    public MatchesPage load() {
        load("/matches");
        waitForPageLoad();
        return this;
    }

    public boolean waitForMatchesUrl() {
        return wait.until(ExpectedConditions.urlContains("/matches"));
    }

    /** Waits for the page to finish loading (cards, empty state or error). */
    public void waitForResult() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(CARD),
                ExpectedConditions.visibilityOfElementLocated(EMPTY),
                ExpectedConditions.visibilityOfElementLocated(ERROR)));
    }

    /** Score text (e.g. "100%") on the card for this member name, or null if not listed. */
    public String getScoreFor(String fullName) {
        waitForResult();
        for (WebElement card : driver.findElements(CARD)) {
            if (card.findElement(By.cssSelector("[data-testid='match-name']")).getText().trim().equals(fullName)) {
                return card.findElement(By.cssSelector("[data-testid='match-score']")).getText().trim();
            }
        }
        return null;
    }

    public String getErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
