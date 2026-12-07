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

/** #9: Members, Discover (Featured) and Discover Hub show only real people; profile popup shows "Where you differ". */
public class RealMembersTest extends BaseTest {

    private static final String REJECTED = "x.y.bad";
    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(15)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }
    private void go(String token, String path) {
        setAuthToken(getDriver(), token);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
    }
    private String realToken() {
        String t = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (t == null || t.isBlank() || t.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        return t;
    }
    private static final String[] OLD_FAKES = {"Sneha Gupta", "Kavya Nair", "Priya Sharma, 27", "Meera Joshi", "pravatar"};

    @DataProvider(name = "pages")
    public Object[][] pages() {
        return new Object[][]{{"/members", "members-error"}, {"/discover", "discover-error"}, {"/discover-hub", "hub-error"},
                {"/discover-hub?tab=online", "hub-error"}, {"/discover-hub?tab=new", "hub-error"}, {"/discover-hub?tab=visited", "hub-error"}};
    }

    @Test(dataProvider = "pages")
    public void verifyNoFakePeopleWhenDataUnavailable(String path, String errorId) {
        go(REJECTED, path);
        Assert.assertTrue(w().until(ExpectedConditions.visibilityOfElementLocated(id(errorId))).getText().contains("session"), path);
        String html = getDriver().getPageSource();
        for (String fake : OLD_FAKES) Assert.assertFalse(html.contains(fake), path + " still has mock data: " + fake);
    }

    @Test
    public void verifyHubTabIsInTheUrl() {
        go(REJECTED, "/discover-hub");
        Assert.assertEquals(getDriver().findElement(id("hub-tab-featured")).getAttribute("aria-selected"), "true");
        getDriver().findElement(id("hub-tab-new")).click();
        w().until(ExpectedConditions.urlContains("tab=new"));
        getDriver().navigate().refresh();
        w().until(ExpectedConditions.attributeToBe(id("hub-tab-new"), "aria-selected", "true"));
    }

    // Previous searches are the viewer's own (this browser); "Search again" pre-fills Advanced Search
    @Test
    public void verifyPreviousSearchReRunsWithSameFilters() {
        go(REJECTED, "/discover-hub?tab=previous");
        ((JavascriptExecutor) getDriver()).executeScript("localStorage.setItem('lil_recent_searches', JSON.stringify([" +
                "{query:'in Pune, Software Engineer', filters:{ageMin:24, ageMax:30, city:'Pune', occupation:'Software Engineer'}, total:3, at:new Date().toISOString()}]));");
        getDriver().navigate().refresh();
        WebElement row = w().until(ExpectedConditions.visibilityOfElementLocated(id("recent-search")));
        Assert.assertTrue(row.getText().contains("in Pune, Software Engineer"));
        row.findElement(id("recent-search-again")).click();
        w().until(ExpectedConditions.urlContains("tab=advanced"));
        Assert.assertEquals(w().until(ExpectedConditions.visibilityOfElementLocated(id("search-filter-city"))).getAttribute("value"), "Pune");
        Assert.assertEquals(getDriver().findElement(id("search-filter-occupation")).getAttribute("value"), "Software Engineer");
    }

    // REAL: Members grid → popup with real compatibility (score, confidence, differ/agree tabs)
    @Test
    public void verifyMemberPopupShowsRealComparison() {
        go(realToken(), "/members");
        w().until(ExpectedConditions.elementToBeClickable(id("members-card"))).click();
        w().until(ExpectedConditions.visibilityOfElementLocated(id("member-compat")));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("profile="), "popup is in the URL");
        Assert.assertFalse(getDriver().findElement(id("member-compat-summary")).getText().isBlank());
        for (String tab : new String[]{"differ", "agree", "unanswered"}) {
            getDriver().findElement(id("member-compat-tab-" + tab)).click();
            Assert.assertEquals(getDriver().findElement(id("member-compat-tab-" + tab)).getAttribute("aria-selected"), "true");
        }
        getDriver().navigate().back();
        w().until(ExpectedConditions.invisibilityOfElementLocated(id("member-profile-modal")));
    }

    // REAL: Discover — Skip moves to the next person
    @Test
    public void verifyDiscoverSkipShowsNextPerson() {
        go(realToken(), "/discover");
        WebElement card = w().until(ExpectedConditions.visibilityOfElementLocated(id("discover-card")));
        String first = card.getAttribute("data-user-id");
        if (getDriver().getPageSource().contains("1 / 1")) throw new SkipException("only one featured person");
        getDriver().findElement(id("discover-skip")).click();
        w().until(d -> !first.equals(d.findElement(id("discover-card")).getAttribute("data-user-id")));
    }
}
