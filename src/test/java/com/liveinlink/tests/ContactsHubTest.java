package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/** /contacts on real data: My Picks, I'm Their Pick, Recent Visitors. */
public class ContactsHubTest extends BaseTest {

    private static final String REJECTED = "x.y.bad";

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String testId) { return By.cssSelector("[data-testid='" + testId + "']"); }

    private void open(String token, String query) {
        setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/contacts" + query);
        w().until(d -> d.findElements(id("contacts-loading")).isEmpty());
    }

    @DataProvider(name = "tabs")
    public Object[][] tabs() {
        return new Object[][]{{"mypicks"}, {"theirpick"}, {"visitors"}};
    }

    // No fake people, ever: with a rejected login every tab shows the error, nobody invented
    @Test(dataProvider = "tabs")
    public void verifyNoFakeContactsWhenDataUnavailable(String tab) {
        open(REJECTED, "?tab=" + tab);
        Assert.assertTrue(getDriver().findElement(id("contacts-error")).getText().contains("session"), tab);
        Assert.assertTrue(getDriver().findElements(id("contact-card")).isEmpty(), tab + ": no cards");
        String text = getDriver().findElement(By.tagName("body")).getText();
        for (String fake : new String[]{"Priya Sharma", "Riya Kapoor", "Meera Joshi", "Ananya Mehta"}) {
            Assert.assertFalse(text.contains(fake), "old mock person: " + fake);
        }
    }

    @Test
    public void verifyTabAndFilterLiveInTheUrl() {
        open(REJECTED, "");
        Assert.assertEquals(getDriver().findElement(id("contacts-tab-mypicks")).getAttribute("aria-selected"), "true", "default tab");
        getDriver().findElement(id("contacts-tab-visitors")).click();
        w().until(ExpectedConditions.urlContains("tab=visitors"));
        getDriver().findElement(id("contacts-filter-repeat")).click();
        w().until(ExpectedConditions.urlContains("filter=repeat"));
        getDriver().navigate().refresh();
        w().until(ExpectedConditions.attributeToBe(id("contacts-filter-repeat"), "aria-pressed", "true"));
        Assert.assertEquals(getDriver().findElement(id("contacts-tab-visitors")).getAttribute("aria-selected"), "true");
    }

    @Test
    public void verifyStandardHeaderWithDashboardButton() {
        open(REJECTED, "");
        WebElement actions = getDriver().findElement(id("page-header-actions"));
        Assert.assertFalse(actions.findElements(id("back-dashboard")).isEmpty(), "Dashboard button in the header link row");
        Assert.assertTrue(getDriver().findElement(id("page-header-brand")).getRect().y < actions.getRect().y, "logo row above links");
    }

    // REAL: like a member via the API → shows in My Picks → Unlike from the card removes it
    @Test
    public void verifyLikeShowsInMyPicksAndUnlikeRemoves() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (token == null || token.isBlank() || token.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        open(token, "?tab=mypicks");
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        String api = System.getProperty("API_BASE_URL", "http://localhost:8081/api");
        String target = (String) js.executeAsyncScript(
                "const cb=arguments[arguments.length-1]; const h={Authorization:'Bearer '+localStorage.getItem('lil_token')};" +
                "fetch(arguments[0]+'/users/search?limit=1',{headers:h}).then(r=>r.json()).then(j=>{const id=j.results[0].userId;" +
                "return fetch(arguments[0]+'/users/'+id+'/like',{method:'POST',headers:h}).then(()=>cb(id));}).catch(e=>cb('ERR '+e));", api);
        Assert.assertFalse(target.startsWith("ERR"), target);
        getDriver().navigate().refresh();
        By card = By.cssSelector("[data-testid='contact-card'][data-user-id='" + target + "']");
        w().until(ExpectedConditions.visibilityOfElementLocated(card));
        getDriver().findElement(card).findElement(id("contact-unlike")).click();
        w().until(ExpectedConditions.invisibilityOfElementLocated(card));
    }
}
