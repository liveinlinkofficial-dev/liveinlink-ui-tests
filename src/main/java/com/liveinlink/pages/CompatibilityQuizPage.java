package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for /compatibility-quiz (category selection → topics → summary). */
public class CompatibilityQuizPage extends BasePage {

    private static final By START_BUTTON = By.xpath("//button[contains(.,'Start building')]");
    private static final By TOPIC_TITLE  = By.tagName("h2");
    private static final By SKIP_TOPIC   = By.xpath("//button[normalize-space()='Skip topic']");
    private static final By NEXT_TOPIC   = By.xpath("//button[contains(.,'Next Topic') or contains(.,'See Summary')]");
    private static final By SAVE_MATCHES = By.cssSelector("[data-testid='quiz-save-find-matches']");

    public CompatibilityQuizPage(WebDriver driver) {
        super(driver);
    }

    private static final By EDIT_ANSWERS = By.cssSelector("[data-testid='quiz-edit-answers']");

    /** Opens the quiz on the category screen (or on the summary when answers are already saved). */
    public CompatibilityQuizPage load() {
        load("/compatibility-quiz");
        waitForPageLoad();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(START_BUTTON),
                ExpectedConditions.visibilityOfElementLocated(EDIT_ANSWERS)));
        return this;
    }

    public boolean isSummaryShown() {
        return !driver.findElements(EDIT_ANSWERS).isEmpty();
    }

    public void clickEditAnswers() {
        click(EDIT_ANSWERS);
        wait.until(ExpectedConditions.visibilityOfElementLocated(START_BUTTON));
    }

    public boolean isOptionSelected(String optionText) {
        By option = By.xpath("//*[@data-testid='quiz-option'][contains(normalize-space(.),\"" + optionText + "\")]");
        return "true".equals(wait.until(ExpectedConditions.visibilityOfElementLocated(option)).getAttribute("aria-pressed"));
    }

    /** All categories start selected; clicking a category label toggles it off. */
    public void deselectCategory(String label) {
        click(By.xpath("//*[normalize-space(text())='" + label + "']"));
    }

    public void startQuiz() {
        click(START_BUTTON);
    }

    public String getTopicTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TOPIC_TITLE)).getText().trim();
    }

    /** Clicks an answer option and waits until the app marks it selected (aria-pressed="true"). */
    public void selectOption(String optionText) {
        By option = By.xpath("//*[@data-testid='quiz-option'][contains(normalize-space(.),\"" + optionText + "\")]");
        click(option);
        wait.until(ExpectedConditions.attributeToBe(option, "aria-pressed", "true"));
    }

    /** Next/Skip animate for ~280 ms; wait until the topic title actually changes. */
    public void nextTopic() { advance(NEXT_TOPIC); }
    public void skipTopic() { advance(SKIP_TOPIC); }

    private void advance(By button) {
        String before = getTopicTitle();
        click(button);
        wait.until(d -> {
            var titles = d.findElements(TOPIC_TITLE);
            return titles.isEmpty() || !titles.get(0).getText().trim().equals(before)
                    || !d.findElements(SAVE_MATCHES).isEmpty();
        });
    }

    public void clickSaveAndFindMatches() {
        click(SAVE_MATCHES);
    }
}
