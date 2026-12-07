package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.DashboardPage;
import com.liveinlink.utils.ConfigEnum;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** /dashboard: bottom-left Logout ends the session. */
public class DashboardTest extends BaseTest {

    private DashboardPage openDashboard() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new DashboardPage(getDriver()).load();
    }

    @Test
    public void verifySidebarMyProfileOpensMyProfileTab() {
        DashboardPage dashboard = openDashboard();
        dashboard.clickNav("profile");
        Assert.assertTrue(dashboard.waitForUrl("/profile-hub?tab=myprofile"),
                "Sidebar My Profile should open ?tab=myprofile, but URL was: " + dashboard.getCurrentUrl());
        Assert.assertTrue(dashboard.isProfileHubTabSelected("myprofile"), "My Profile tab should be selected");
    }

    // Each people section: clicking a card opens THAT person's profile in a popup on the Dashboard
    @DataProvider(name = "peopleSections")
    public Object[][] peopleSections() {
        return new Object[][] { {"match"}, {"featured"}, {"new-joiner"}, {"visitor"}, {"online"} };
    }

    @Test(dataProvider = "peopleSections")
    public void verifyPersonCardOpensThatProfile(String section) {
        DashboardPage dashboard = openDashboard();
        dashboard.waitForDataLoaded();
        int cards = dashboard.countCards(section);
        if (cards == 0) throw new SkipException("No '" + section + "' cards for this account right now (real data)");
        int index = Math.min(1, cards - 1);                          // 2nd card when possible: catches "always the first"
        String cardName = dashboard.getPersonCardName(section, index).split(",")[0];

        dashboard.clickPersonCard(section, index);
        Assert.assertTrue(dashboard.getOpenProfileName().startsWith(cardName),
                "Popup should show " + cardName + " but showed " + dashboard.getOpenProfileName());
        Assert.assertTrue(dashboard.getCurrentUrl().contains("/dashboard"), "Stays on the Dashboard");
    }

    // ── Real data, no fake people ─────────────────────────────────────
    private static final String REJECTED = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1MDY4NmM1MC1lYzlhLTQxZDItOWJkMy1lYTgxNGVjNjE0YjAiLCJleHAiOjQxMDI0NDQ4MDB9.bad";

    /** Every API call fails (rejected token): the page must show empty states and zeros, never invented people. */
    @Test
    public void verifyNoFakePeopleWhenDataIsUnavailable() {
        setAuthToken(getDriver(), REJECTED);
        DashboardPage dashboard = new DashboardPage(getDriver()).load();
        dashboard.waitForDataLoaded();
        String text = dashboard.bodyText();
        for (String fake : new String[]{"Meera Joshi", "Priya Sharma", "Kavya Nair", "Sneha Gupta", "142", "3 new matches"}) {
            Assert.assertFalse(text.contains(fake), "Old mock data still on the Dashboard: " + fake);
        }
        Assert.assertTrue(dashboard.imageSources().stream().noneMatch(src -> src.contains("pravatar")), "no stock photos");
        for (String key : new String[]{"views", "likes", "matches", "messages"}) {
            Assert.assertEquals(dashboard.getStatValue(key), "0", key);
        }
        for (String empty : new String[]{"dashboard-empty-matches", "dashboard-empty-visitors", "dashboard-empty-new-joiners",
                "dashboard-empty-online", "dashboard-empty-activity"}) {
            Assert.assertTrue(dashboard.isPresent(empty), "empty state shown: " + empty);
        }
    }

    @Test
    public void verifyGreetingFollowsTimeOfDay() {
        setAuthToken(getDriver(), REJECTED);
        DashboardPage dashboard = new DashboardPage(getDriver()).load();
        Object hour = ((org.openqa.selenium.JavascriptExecutor) getDriver()).executeScript("return new Date().getHours();");
        int h = ((Number) hour).intValue();
        String expected = h >= 5 && h < 12 ? "Good morning" : h >= 12 && h < 17 ? "Good afternoon" : "Good evening";
        Assert.assertTrue(dashboard.greeting().startsWith(expected), dashboard.greeting());
    }

    /** The 4 numbers on screen equal what the server says (needs a real token). */
    @Test
    public void verifyStatsMatchServerSummary() {
        DashboardPage dashboard = openDashboard();
        dashboard.waitForDataLoaded();
        String json = (String) ((org.openqa.selenium.JavascriptExecutor) getDriver()).executeAsyncScript(
                "const cb = arguments[arguments.length-1];" +
                "fetch(arguments[0] + '/users/activity/summary', {headers:{Authorization:'Bearer ' + localStorage.getItem('lil_token')}})" +
                ".then(r => r.text()).then(cb).catch(e => cb('ERR ' + e));",
                System.getProperty("API_BASE_URL", "http://localhost:8081/api"));
        if (json.startsWith("ERR") || !json.contains("profileViews")) throw new SkipException("summary unavailable: " + json);
        java.util.Map<String, String> want = java.util.Map.of("views", "profileViews", "likes", "likesReceived",
                "matches", "mutualLikes", "messages", "unreadMessages");
        for (var e : want.entrySet()) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"" + e.getValue() + "\":(\\d+)").matcher(json);
            Assert.assertTrue(m.find(), e.getValue());
            Assert.assertEquals(dashboard.getStatValue(e.getKey()), m.group(1), e.getKey());
        }
        dashboard.openStat("likes");
        Assert.assertEquals(dashboard.statModalRows(), Integer.parseInt(dashboard.getStatValue("likes")),
                "Likes pop-up lists the same number of people as the card");
    }

    @Test
    public void verifySidebarToggleIsVisibleAndCollapses() {
        DashboardPage dashboard = openDashboard();
        var size = dashboard.getSidebarToggleSize();
        Assert.assertTrue(size.getWidth() >= 28 && size.getHeight() >= 28,
                "Sidebar arrow should be a visible button (>= 28px), was " + size);
        Assert.assertEquals(dashboard.getSidebarToggleLabel(), "Collapse sidebar");
        int expandedEdge = dashboard.getSidebarToggleRightEdge();

        dashboard.clickSidebarToggle();
        Assert.assertEquals(dashboard.getSidebarToggleLabel(), "Expand sidebar");
        Assert.assertTrue(dashboard.waitForSidebarToggleEdgeBelow(expandedEdge - 100),   // width animates
                "Sidebar should narrow when collapsed: toggle edge " + expandedEdge + " -> "
                        + dashboard.getSidebarToggleRightEdge());

        // Bug 2026-11-26: collapsed, the arrow was pushed out of the 68px sidebar and clipped to a "(" sliver.
        // Size and position checks above still passed (clipping doesn't change size), so check what is really on screen:
        new org.openqa.selenium.support.ui.WebDriverWait(getDriver(), java.time.Duration.ofSeconds(5)).until(d ->
                Boolean.TRUE.equals(((org.openqa.selenium.JavascriptExecutor) d).executeScript(
                        "const b = document.querySelector(\"[data-testid='sidebar-toggle']\").getBoundingClientRect();"
                                + "const side = document.querySelector(\"[data-testid='sidebar-header']\").parentElement.getBoundingClientRect();"
                                + "const x = b.left + b.width / 2, y = b.top + b.height / 2;"
                                + "const inside = b.left >= side.left - 0.5 && b.right <= side.right + 0.5;"
                                + "const hit = document.elementFromPoint(x, y)?.closest(\"[data-testid='sidebar-toggle']\");"
                                + "return inside && !!hit;")));   // fully inside the sidebar AND the thing you'd click is the arrow

        dashboard.clickSidebarToggle();
        Assert.assertEquals(dashboard.getSidebarToggleLabel(), "Collapse sidebar");
    }

    // My Profile → Basic Info / About Me must open the form with saved data, not an empty signup form
    @DataProvider(name = "profileLinks")
    public Object[][] profileLinks() {
        return new Object[][] { {"basic", "tab=basic"}, {"about", "tab=about"}, {"photos", "tab=photo"} };
    }

    @Test(dataProvider = "profileLinks")
    public void verifyMyProfileLinkOpensEditModeWithSavedData(String section, String expectedTab) {
        DashboardPage dashboard = openDashboard();
        dashboard.clickProfileSection(section);
        Assert.assertTrue(dashboard.waitForUrl("mode=edit&" + expectedTab),
                "Should open the edit form on " + expectedTab + ", URL was " + dashboard.getCurrentUrl());

        com.liveinlink.pages.ProfileSetupPage setup = new com.liveinlink.pages.ProfileSetupPage(getDriver()).waitForSavedData();
        if (section.equals("basic")) {
            Assert.assertFalse(setup.getFullName().isBlank(), "Basic Info should show the saved name");
        }
    }

    @Test
    public void verifyPersonalityQuizLinkOpensEditMode() {
        DashboardPage dashboard = openDashboard();
        dashboard.clickProfileSection("onboarding");
        Assert.assertTrue(dashboard.waitForUrl("/onboarding?mode=edit"), "URL was " + dashboard.getCurrentUrl());
    }

    @Test
    public void verifyLogoutClearsSessionAndBlocksDashboard() {
        DashboardPage dashboard = openDashboard();
        Assert.assertTrue(dashboard.isLogoutVisible(), "Logout button should be on the dashboard");

        dashboard.clickLogout();
        Assert.assertTrue(dashboard.waitForUrl("/login"),
                "Logout should go to /login, but URL was: " + dashboard.getCurrentUrl());
        Assert.assertNull(dashboard.getLocalStorage("lil_token"), "lil_token should be removed");
        Assert.assertNull(dashboard.getLocalStorage("lil_user"),  "lil_user should be removed");

        // Protected route: after logout the dashboard must redirect back to login
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/dashboard");
        Assert.assertTrue(dashboard.waitForUrl("/login"),
                "Dashboard should redirect to /login after logout, but URL was: " + dashboard.getCurrentUrl());
    }
}
