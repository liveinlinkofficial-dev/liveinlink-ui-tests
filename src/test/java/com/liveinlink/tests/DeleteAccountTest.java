package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.LandingPage;
import com.liveinlink.pages.ProfileHubPage;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * My Account → Delete Account. Most tests NEVER delete anything: they check the confirmation guard,
 * or use a token the server rejects. The one real deletion needs a THROWAWAY account:
 *   -DAUTH_TOKEN_DELETE_ME=<jwt of a test account you are happy to lose>
 */
public class DeleteAccountTest extends BaseTest {

    private ProfileHubPage myAccount(String token) {
        setAuthToken(getDriver(), token);
        return new ProfileHubPage(getDriver()).loadMyAccountTab();
    }

    private String anyToken() {
        String t = System.getProperty("AUTH_TOKEN_EXISTING_USER", linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (t == null || t.isBlank()) throw new SkipException("AUTH_TOKEN_EXISTING_USER not set");
        return t;
    }

    private String localStorageToken() {
        return (String) ((JavascriptExecutor) getDriver()).executeScript("return localStorage.getItem('lil_token');");
    }

    @DataProvider(name = "notTheWord")
    public Object[][] notTheWord() {
        return new Object[][]{{""}, {"delete"}, {"Delete"}, {"DELET"}, {"DELETE ME"}, {"yes"}};
    }

    @Test(dataProvider = "notTheWord")
    public void verifyDeleteStaysDisabledUntilExactWord(String typed) {
        ProfileHubPage page = myAccount(anyToken());
        page.openDeleteAccount();
        page.typeDeleteConfirmation(typed);
        Assert.assertFalse(page.isDeleteConfirmEnabled(), "'" + typed + "' must not unlock deletion");
    }

    @Test
    public void verifyTypingDeleteUnlocksButton() {
        ProfileHubPage page = myAccount(anyToken());
        page.openDeleteAccount();
        Assert.assertFalse(page.isDeleteConfirmEnabled(), "Disabled before typing");
        page.typeDeleteConfirmation("DELETE");
        Assert.assertTrue(page.isDeleteConfirmEnabled(), "Typing DELETE should enable the button");
    }

    @Test
    public void verifyCancelAndEscapeCloseWithoutDeleting() {
        ProfileHubPage page = myAccount(anyToken());
        page.openDeleteAccount();
        page.typeDeleteConfirmation("DELETE");
        page.clickDeleteCancel();
        page.waitForDeleteModalClosed();

        page.openDeleteAccount();
        page.pressEscape();
        page.waitForDeleteModalClosed();
        Assert.assertNotNull(localStorageToken(), "Still logged in after cancelling");
    }

    // A token the server rejects: deletion fails, user sees an error and is NOT logged out
    @Test
    public void verifyFailedDeleteKeepsUserLoggedIn() {
        String rejected = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1MDY4NmM1MC1lYzlhLTQxZDItOWJkMy1lYTgxNGVjNjE0YjAiLCJleHAiOjQxMDI0NDQ4MDB9.invalid-signature";
        ProfileHubPage page = myAccount(rejected);
        page.openDeleteAccount();
        page.typeDeleteConfirmation("DELETE");
        page.clickDeleteConfirm();
        Assert.assertTrue(page.waitForDeleteError().contains("Nothing was removed"));
        Assert.assertTrue(page.isDeleteModalOpen(), "Modal stays open");
        Assert.assertEquals(localStorageToken(), rejected, "Must not log out when deletion failed");
    }

    @Test
    public void verifyLandingShowsDeletedNoticeOnlyAfterDeletion() {
        LandingPage landing = new LandingPage(getDriver());
        getDriver().get(com.liveinlink.utils.ConfigEnum.valueOf(com.liveinlink.utils.ConfigEnum.BASE_URL) + "/?deleted=1");
        Assert.assertTrue(landing.isPresent("landing-account-deleted"), "Notice after deletion");
        landing.load();
        Assert.assertFalse(landing.isPresent("landing-account-deleted"), "No notice on a normal visit");
    }

    // REAL deletion: only with a throwaway account's token
    @Test
    public void verifyRealDeletionLogsOutAndAccountIsGone() {
        String throwaway = System.getProperty("AUTH_TOKEN_DELETE_ME");
        if (throwaway == null || throwaway.isBlank()) {
            throw new SkipException("Set -DAUTH_TOKEN_DELETE_ME=<throwaway account jwt> to run a real deletion");
        }
        ProfileHubPage page = myAccount(throwaway);
        page.openDeleteAccount();
        page.typeDeleteConfirmation("DELETE");
        page.clickDeleteConfirm();
        new WebDriverWait(getDriver(), Duration.ofSeconds(20)).until(ExpectedConditions.urlContains("deleted=1"));
        Assert.assertNull(localStorageToken(), "Token removed after deletion");
        String status = apiFromBrowserWithToken(throwaway, "GET", "/users/profile");
        Assert.assertEquals(status, "403", "Deleted account's token must stop working");
    }

    private String apiFromBrowserWithToken(String token, String method, String path) {
        Object s = ((JavascriptExecutor) getDriver()).executeAsyncScript(
                "const cb = arguments[arguments.length-1];" +
                "fetch(arguments[0] + arguments[1], {method: arguments[2], headers: {Authorization: 'Bearer ' + arguments[3]}})" +
                ".then(r => cb(String(r.status))).catch(e => cb('ERR ' + e));",
                System.getProperty("API_BASE_URL", "http://localhost:8081/api"), path, method, token);
        return String.valueOf(s);
    }
}
