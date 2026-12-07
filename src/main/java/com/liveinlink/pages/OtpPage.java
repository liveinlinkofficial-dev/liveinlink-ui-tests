package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class OtpPage extends BasePage {

    private static final String PAGE_NAME = "OTP Page";

    @FindBy(xpath = "//input[@placeholder = 'Enter 6-digit OTP']")
    private WebElement otpInput;

    @FindBy(xpath = "//button[contains(text(),'Verify')]")
    private WebElement verifyButton;

    @FindBy(css = "[data-testid='otp-error']")   // was ".error-message", which the page never had
    private WebElement errorMessage;

    @FindBy(xpath = "//*[contains(text(),'Welcome')]")
    private WebElement successMessage;

    public OtpPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public OtpPage load() {
        // OTP page is reached via login flow, not direct URL
        isHeaderVisible();
        return this;
    }

    public boolean isHeaderVisible() {
        return isDisplayed(otpInput);
    }

    public boolean isOtpInputDisplayed() {
        return isDisplayed(otpInput);
    }

    public void enterOtp(String otp) {
        type(otpInput, otp);
    }

    public void clickVerify() {
        click(verifyButton);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorText() {
        return isDisplayed(errorMessage) ? errorMessage.getText().trim() : "";
    }

    public boolean isLoginSuccessful() {
        return isDisplayed(successMessage);
    }

    public void verifyOtp(String otp) {
        enterOtp(otp);
        clickVerify();
    }
}
