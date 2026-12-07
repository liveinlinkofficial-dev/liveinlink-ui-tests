package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class OnboardingPage extends BasePage {

    private static final String PAGE_NAME = "Onboarding Page";

    @FindBy(tagName = "h2")
    private WebElement questionText;

    @FindBy(xpath = "//button[.//*[name()='svg']//*[@d='M7.5 5L12.5 10L7.5 15']]")
    private WebElement nextButton;

    @FindBy(xpath = "//button[.//*[name()='svg']//*[@d='M12.5 15L7.5 10L12.5 5']]")
    private WebElement backButton;

    @FindBy(xpath = "//*[contains(text(),\"You're all set\")]")
    private WebElement successMessage;

    // Category intro screen shown before the first question of each category
    private static final By INTRO_NEXT_BUTTON = By.xpath("//button[contains(.,\"Let's go\")]");

    public OnboardingPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public OnboardingPage load() {
        load("/onboarding");
        isHeaderVisible();
        dismissCategoryIntroIfPresent();
        return this;
    }

    /** Clicks "Let's go →" on the category intro screen, if it is showing. */
    public void dismissCategoryIntroIfPresent() {
        if (isDisplayed(INTRO_NEXT_BUTTON)) {
            click(INTRO_NEXT_BUTTON);
            isHeaderVisible();
        }
    }

    public boolean isHeaderVisible() {
        return isDisplayed(questionText);
    }

    public static By optionByText(String text) {
        return By.xpath("//button[contains(.,'" + text + "')]");
    }

    public String getCurrentQuestion() {
        return getText(questionText);
    }

    public void selectOption(String optionText) {
        click(optionByText(optionText));
    }

    public void clickNext() {
        click(nextButton);
    }

    public void clickBack() {
        click(backButton);
    }

    public boolean isOnboardingComplete() {
        return isDisplayed(successMessage);
    }

    public boolean isOptionSelected(String optionText) {
        return isDisplayed(optionByText(optionText));
    }

    // Counter ("1 / 35") must sit inside the header block, together with the progress bar
    private static final By COUNTER_IN_HEADER =
            By.cssSelector("[data-testid='onboarding-header'] [data-testid='onboarding-counter']");

    public boolean isCounterInsideHeader() {
        return isDisplayed(COUNTER_IN_HEADER);
    }

    public String getCounterText() {
        return wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                .visibilityOfElementLocated(COUNTER_IN_HEADER)).getText().trim();
    }

    public void answerAndProceed(String optionText) {
        selectOption(optionText);
        clickNext();
    }

    // ─── Multi-select chip questions (style: "chips") ───────────────────────
    private static final By FIRST_LIST_OPTION = By.cssSelector("[data-testid='onboarding-option']");
    private static final By CHIP              = By.cssSelector("[data-testid='onboarding-chip']");

    /** Picks the first list option and presses Next until the given question is showing (max 15 steps). */
    public void skipToQuestion(String questionText) {
        for (int i = 0; i < 15 && !getCurrentQuestion().equals(questionText); i++) {
            if (!driver.findElements(INTRO_NEXT_BUTTON).isEmpty()) {   // instant check, no timeout wait
                dismissCategoryIntroIfPresent();
            }
            if (getCurrentQuestion().equals(questionText)) break;
            String before = getCurrentQuestion();
            driver.findElements(FIRST_LIST_OPTION).get(0).click();
            clickNext();
            wait.until(d -> !getCurrentQuestion().equals(before));
        }
    }

    public java.util.List<WebElement> getChips() {
        return wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfAllElementsLocatedBy(CHIP));
    }

    public WebElement getChip(String label) {
        return getChips().stream().filter(c -> c.getText().replace("✓", "").trim().equals(label))
                .findFirst().orElseThrow(() -> new AssertionError("No chip: " + label));
    }

    /** Number of chips on the first row (same top Y as the first chip). */
    public int getChipsInFirstRow() {
        var chips = getChips();
        int top = chips.get(0).getLocation().getY();
        return (int) chips.stream().filter(c -> Math.abs(c.getLocation().getY() - top) <= 2).count();
    }

    public boolean isChipSelected(String label) {
        return "true".equals(getChip(label).getAttribute("aria-pressed"));
    }

    public String getChipBackground(String label) {
        return getChip(label).getCssValue("background-color");
    }

    public void clickChip(String label) {
        getChip(label).click();
    }

    public long getSelectedChipCount() {
        return getChips().stream().filter(c -> "true".equals(c.getAttribute("aria-pressed"))).count();
    }

    public boolean isListOptionPressed(String text) {
        return driver.findElements(FIRST_LIST_OPTION).stream()
                .anyMatch(e -> e.getText().contains(text) && "true".equals(e.getAttribute("aria-pressed")));
    }

    public boolean isPresent(String testId) {
        return !driver.findElements(By.cssSelector("[data-testid='" + testId + "']")).isEmpty();
    }

    public boolean isIntroScreenShown() {
        return !driver.findElements(INTRO_NEXT_BUTTON).isEmpty();
    }

    public void clickSaveChanges() {
        click(By.cssSelector("[data-testid='onboarding-save']"));
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("/profile-hub?tab=myinfo"));
    }

    /** Text of ProfileHub → My Info → "Personality & Onboarding" card. */
    public String getPersonalityCardText() {
        return wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='info-personality']"))).getText();
    }

    public OnboardingPage loadEditMode() {
        load("/onboarding?mode=edit");
        isHeaderVisible();
        dismissCategoryIntroIfPresent();
        return this;
    }

    public boolean isListOptionLayoutShown() {
        return !driver.findElements(By.cssSelector("[data-testid='onboarding-option-list']")).isEmpty();
    }
}
