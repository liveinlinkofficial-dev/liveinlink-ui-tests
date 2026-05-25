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

    public OnboardingPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public OnboardingPage load() {
        load("/onboarding");
        isHeaderVisible();
        return this;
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

    public void answerAndProceed(String optionText) {
        selectOption(optionText);
        clickNext();
    }
}
