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

    // /login opens on a welcome screen (step 0); the phone form is behind "Already have an account? Sign in"
    private static final org.openqa.selenium.By SIGN_IN_LINK =
            org.openqa.selenium.By.xpath("//button[contains(.,'Already have an account')]");

    public LoginPage load() {
        // Firebase test mode (dev builds only): skips reCAPTCHA for the Firebase console's TEST phone numbers.
        // Without it Google shows an image puzzle to Selenium and the flow stops after "Send OTP".
        load("/");
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("localStorage.setItem('lil_auth_test_mode', '1');");
        load("/login");
        waitForPageLoad();
        click(SIGN_IN_LINK);
        isHeaderVisible();   // waits for the phone input
        return this;
    }

    public boolean isHeaderVisible() {
        return isDisplayed(phoneInput);
    }

    private static final org.openqa.selenium.By COUNTRY =
            org.openqa.selenium.By.cssSelector("[data-testid='login-country']");
    private static final org.openqa.selenium.By PREVIEW =
            org.openqa.selenium.By.cssSelector("[data-testid='login-phone-preview']");

    /**
     * Accepts "+919999999999" (picks the country whose code matches, longest code first) or a plain
     * national number (keeps the selected country). The number field itself only takes digits.
     */
    public void enterPhoneNumber(String phone) {
        String digits = phone;
        if (phone.startsWith("+")) {
            String all = phone.replaceAll("\\D", "");
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(driver.findElement(COUNTRY));
            WebElement best = null;
            int bestLen = 0;
            for (WebElement o : select.getOptions()) {
                String dial = o.getText().replaceAll(".*\\+(\\d+).*", "$1");
                if (all.startsWith(dial) && dial.length() > bestLen) { best = o; bestLen = dial.length(); }
            }
            if (best == null) throw new IllegalArgumentException("No country code matches " + phone);
            select.selectByValue(best.getAttribute("value"));
            digits = all.substring(bestLen);
        }
        type(phoneInput, digits);
    }

    public void selectCountry(String iso) {
        new org.openqa.selenium.support.ui.Select(driver.findElement(COUNTRY)).selectByValue(iso);
    }

    public String getSelectedCountry() {
        return new org.openqa.selenium.support.ui.Select(driver.findElement(COUNTRY)).getFirstSelectedOption().getAttribute("value");
    }

    /** Simulates a paste (one input event with the whole text), unlike sendKeys which types key by key. */
    public void pastePhone(String text) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "const el = arguments[0];" +
                "Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(el, arguments[1]);" +
                "el.dispatchEvent(new Event('input', { bubbles: true }));", phoneInput, text);
    }

    public String getSelectedCountryText() {
        return new org.openqa.selenium.support.ui.Select(driver.findElement(COUNTRY)).getFirstSelectedOption().getText().trim();
    }

    public int getCountryBoxWidth() { return driver.findElement(COUNTRY).getSize().getWidth(); }
    public int getPhoneBoxWidth()   { return phoneInput.getSize().getWidth(); }

    public String getPhoneValue() {
        return phoneInput.getAttribute("value");
    }

    public String getPreviewText() {
        return driver.findElement(PREVIEW).getText().trim();
    }

    public void clickSendOtp() {
        click(sendOtpButton);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    /** Text of the login error box (data-testid="login-error"), or "" if none is shown. */
    public String getLoginErrorText() {
        var errors = driver.findElements(org.openqa.selenium.By.cssSelector("[data-testid='login-error']"));
        return errors.isEmpty() ? "" : errors.get(0).getText().trim();
    }

    // ── Terms + Privacy checkbox (Send OTP stays disabled until ticked) ──
    private static final org.openqa.selenium.By TERMS_BOX = org.openqa.selenium.By.cssSelector("[data-testid='login-terms']");

    public void acceptTerms() {
        if (!isTermsAccepted()) click(TERMS_BOX);
    }

    public boolean isTermsAccepted() { return driver.findElement(TERMS_BOX).isSelected(); }

    public boolean isSendOtpEnabled() {
        return driver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='login-send-otp']")).isEnabled();
    }

    /** href + target of the Terms / Privacy links next to the checkbox. */
    public String[] getLegalLink(String which) {
        org.openqa.selenium.WebElement a = driver.findElement(
                org.openqa.selenium.By.cssSelector("[data-testid='login-" + which + "-link']"));
        return new String[]{a.getAttribute("href"), a.getAttribute("target")};
    }

    public OtpPage submitPhoneNumber(String phone) {
        enterPhoneNumber(phone);
        acceptTerms();
        clickSendOtp();
        return new OtpPage(driver);
    }
}
