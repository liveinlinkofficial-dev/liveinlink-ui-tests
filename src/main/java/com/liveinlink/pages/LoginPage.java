package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage extends BasePage {

    private static final String PAGE_NAME = "Login Page";

    @FindBy(css = "input[type='tel']")
    private WebElement phoneInput;

    @FindBy(xpath = "//button[contains(text(),'Send OTP')]")
    private WebElement sendOtpButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;

    public LoginPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public LoginPage load() {
        load("");
        isHeaderVisible();
        return this;
    }

    public boolean isHeaderVisible() {
        return isDisplayed(phoneInput);
    }

    public void enterPhoneNumber(String phone) {
        type(phoneInput, phone);
    }

    public void clickSendOtp() {
        click(sendOtpButton);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public OtpPage submitPhoneNumber(String phone) {
        enterPhoneNumber(phone);
        clickSendOtp();
        return new OtpPage(driver);
    }
}
