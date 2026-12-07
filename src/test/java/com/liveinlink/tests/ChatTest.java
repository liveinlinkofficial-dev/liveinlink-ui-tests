package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ChatPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Chat UI. Offline tests use a token the server REJECTS (nothing is sent anywhere): they check refusals,
 * "Not sent · Retry", the length limit. The live test needs two real tokens:
 *   -DAUTH_TOKEN_EXISTING_USER=<you>  -DAUTH_TOKEN_SECOND_USER=<e.g. Priya>
 */
public class ChatTest extends BaseTest {

    private static final String SOMEONE = "d58ad812-22a1-47ff-b4fe-572bd2bc4c06";
    private static final String REJECTED = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1MDY4NmM1MC1lYzlhLTQxZDItOWJkMy1lYTgxNGVjNjE0YjAiLCJleHAiOjQxMDI0NDQ4MDB9.bad";

    private ChatPage offline() {
        setAuthToken(getDriver(), REJECTED);
        return new ChatPage(getDriver()).openWith(SOMEONE);
    }

    @Test
    public void verifyBadLoginIsRefusedByLiveConnection() {
        String err = offline().waitSocketError();
        Assert.assertTrue(err.contains("Live updates are off"), err);
    }

    @Test
    public void verifyHistoryRefusedShowsMessageNotCrash() {
        Assert.assertTrue(offline().waitChatError().contains("isn't available"));
    }

    // The old page showed every message as sent even though nothing was saved
    @Test
    public void verifyUnsavedMessageIsMarkedNotSentWithRetry() {
        ChatPage chat = offline();
        chat.type("hello there");
        chat.pressEnter();
        Assert.assertEquals(chat.inputValue(), "", "draft clears after Enter");
        chat.waitLastBubbleStatus("failed");
        Assert.assertTrue(chat.lastBubble().getText().contains("Not sent"), chat.lastBubble().getText());
        chat.clickRetry();
        chat.waitLastBubbleStatus("failed");        // still rejected, but retried without retyping
        Assert.assertEquals(chat.bubbles().size(), 1, "retry reuses the same bubble");
    }

    @Test
    public void verifyEmptyAndTooLongCantBeSent() {
        ChatPage chat = offline();
        Assert.assertFalse(chat.isSendEnabled(), "empty");
        chat.setDraft("    ");
        Assert.assertFalse(chat.isSendEnabled(), "spaces only");
        chat.setDraft("x".repeat(950));
        Assert.assertTrue(chat.isSendEnabled());
        Assert.assertEquals(chat.counterText(), "950/1000", "counter shows near the limit");
        chat.setDraft("x".repeat(1001));
        Assert.assertFalse(chat.isSendEnabled(), "over 1000");
        chat.setDraft("short");
        Assert.assertFalse(chat.hasCounter(), "no counter for short messages");
    }

    // REAL: you have /chat/<B> open; B sends via the API; it must appear live without reloading
    @Test
    public void verifyMessageArrivesLiveAndReplyIsSaved() {
        String me = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        String other = System.getProperty("AUTH_TOKEN_SECOND_USER");
        if (me == null || me.isBlank() || other == null || other.isBlank() || me.endsWith(".bad")) {
            throw new SkipException("needs -DAUTH_TOKEN_EXISTING_USER and -DAUTH_TOKEN_SECOND_USER (two real accounts)");
        }
        String myId = userIdFromToken(me), otherId = userIdFromToken(other);
        setAuthToken(getDriver(), me);
        ChatPage chat = new ChatPage(getDriver()).openWith(otherId);
        chat.waitConnected();

        String text = "live test " + System.currentTimeMillis();
        Object status = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "const cb = arguments[arguments.length-1];" +
                "fetch(arguments[0] + '/messages', {method:'POST', headers:{'Authorization':'Bearer ' + arguments[1]," +
                "'Content-Type':'application/json'}, body: JSON.stringify({receiverId: arguments[2], content: arguments[3]})})" +
                ".then(r => cb(r.status)).catch(e => cb(String(e)));",
                System.getProperty("API_BASE_URL", "http://localhost:8081/api"), other, myId, text);
        Assert.assertEquals(String.valueOf(status), "200");
        chat.waitForBubbleText(text);                // arrived over the socket, no reload

        String reply = "reply " + System.currentTimeMillis();
        chat.type(reply);
        chat.pressEnter();
        chat.waitLastBubbleStatus("sent");           // saved by the server
        getDriver().navigate().refresh();
        new ChatPage(getDriver()).waitForBubbleText(reply);   // still there after reload = really saved
    }
}
