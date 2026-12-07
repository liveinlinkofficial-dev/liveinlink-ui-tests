package com.liveinlink.pages;

import com.liveinlink.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** /chat and /chat/:userId */
public class ChatPage extends BasePage {

    public ChatPage(WebDriver driver) { super(driver); }

    static By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }

    public ChatPage openWith(String userId) {
        load("/chat/" + userId);
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("chat-input")));
        return this;
    }

    public void type(String text)        { driver.findElement(testId("chat-input")).sendKeys(text); }
    public void pressEnter()             { driver.findElement(testId("chat-input")).sendKeys(Keys.ENTER); }
    public void clickSend()              { click(testId("chat-send")); }
    public boolean isSendEnabled()       { return driver.findElement(testId("chat-send")).isEnabled(); }
    public String inputValue()           { return driver.findElement(testId("chat-input")).getAttribute("value"); }
    public String counterText()          { return driver.findElement(testId("chat-counter")).getText().trim(); }
    public boolean hasCounter()          { return !driver.findElements(testId("chat-counter")).isEmpty(); }

    /** Replace the draft in one input event (fast for long text). */
    public void setDraft(String text) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "const el = arguments[0];" +
                "Object.getOwnPropertyDescriptor(HTMLTextAreaElement.prototype, 'value').set.call(el, arguments[1]);" +
                "el.dispatchEvent(new Event('input', { bubbles: true }));", driver.findElement(testId("chat-input")), text);
    }

    public List<WebElement> bubbles()    { return driver.findElements(testId("chat-message")); }
    public WebElement lastBubble()       { List<WebElement> b = bubbles(); return b.get(b.size() - 1); }

    public void waitLastBubbleStatus(String status) {
        wait.until(d -> !bubbles().isEmpty() && status.equals(lastBubble().getAttribute("data-status")));
    }

    public void waitForBubbleText(String text) {
        wait.until(d -> bubbles().stream().anyMatch(b -> b.getText().contains(text)));
    }

    public void clickRetry()             { click(testId("chat-retry")); }
    public String waitSocketError()      { return wait.until(ExpectedConditions.visibilityOfElementLocated(testId("chat-socket-error"))).getText(); }
    public String waitChatError()        { return wait.until(ExpectedConditions.visibilityOfElementLocated(testId("chat-error"))).getText(); }
    public void waitConnected()          { wait.until(ExpectedConditions.attributeToBe(testId("chat-connection"), "data-connected", "true")); }
    public String partnerName()          { return driver.findElement(testId("chat-partner-name")).getText().trim(); }
}
