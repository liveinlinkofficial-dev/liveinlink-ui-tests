package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.DiscoverHubPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Discover Hub → Advanced Search uses GET /users/search with the chosen filters.
 * Real-data tests need -DAUTH_TOKEN_EXISTING_USER=<jwt> and DevDataSeeder's 60 dev members.
 */
public class AdvancedSearchTest extends BaseTest {

    private DiscoverHubPage loggedIn() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new DiscoverHubPage(getDriver()).openAdvancedSearch();
    }

    @Test
    public void verifyFilteredSearchShowsMembers() {
        DiscoverHubPage page = loggedIn();
        requireAccountSees("FEMALE", "searches for women");
        page.selectFilter("gender", "Female");
        page.selectFilter("smoking", "Never");
        page.search();

        Assert.assertTrue(page.getCountText().contains("found"), "Got: " + page.getCountText());
        Assert.assertTrue(page.getResultCount() > 0, "Female non-smokers aged 22–32 should exist in seed data");
    }

    @Test
    public void verifyNoResultsMessage() {
        DiscoverHubPage page = loggedIn();
        page.typeFilter("city", "Atlantis");
        page.search();

        Assert.assertTrue(page.getCountText().startsWith("No members match"), "Got: " + page.getCountText());
        Assert.assertEquals(page.getResultCount(), 0);
    }

    // Runs with any invalid token: no fake results, clear message instead
    @Test
    public void verifyInvalidTokenShowsSessionExpired() {
        setAuthToken(getDriver(), "invalid-token-for-test");
        DiscoverHubPage page = new DiscoverHubPage(getDriver()).openAdvancedSearch();
        page.search();
        Assert.assertTrue(page.getErrorText().contains("session has expired"), "Got: " + page.getErrorText());
    }
}
