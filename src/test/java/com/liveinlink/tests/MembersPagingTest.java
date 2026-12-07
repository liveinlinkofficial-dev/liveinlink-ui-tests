package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.MembersPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.List;

/**
 * /members "Discover More Members" opens /members/all: real members, best match first, 12 per page,
 * with a top-right Filters panel (Default Filters + Filter by Interest).
 * Needs -DAUTH_TOKEN_EXISTING_USER=<jwt> and DevDataSeeder's 60 members (= 5 pages of 12).
 */
public class MembersPagingTest extends BaseTest {

    private MembersPage open() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
        return new MembersPage(getDriver()).load();
    }

    @Test
    public void verifyMembersPageNoLongerShowsFilterSections() {
        MembersPage page = open();
        Assert.assertFalse(page.pageTextContains("Default Filters Applied"), "/members should not show Default Filters");
        Assert.assertFalse(page.pageTextContains("Filter by Interest"), "/members should not show Filter by Interest");
    }

    @Test
    public void verifyDiscoverMoreShowsFirstPageWithLastPageButton() {
        MembersPage page = open();
        page.clickDiscoverMore();

        Assert.assertTrue(page.getCurrentUrl().contains("/members/all"), "Should open its own page: " + page.getCurrentUrl());
        Assert.assertEquals(page.getCurrentPage(), 1);
        Assert.assertEquals(page.getCardNames().size(), 12, "A full page holds 12 members");
        Assert.assertTrue(page.getPageNumbers().size() <= 10, "At most 10 page numbers: " + page.getPageNumbers());
        Assert.assertTrue(page.isPresent("page-last"), "Not on the last page → 'Last page' shown");
        Assert.assertFalse(page.isPresent("page-first"), "'First page' only appears on the last page");
    }

    @Test
    public void verifyPagesShowDifferentMembersAndBackWorks() {
        MembersPage page = open();
        page.clickDiscoverMore();
        List<String> first = page.getCardNames();

        page.clickPageNumber(2);
        List<String> second = page.getCardNames();
        Assert.assertTrue(second.stream().noneMatch(first::contains), "Page 2 repeats page 1 members: " + second);

        page.back();
        page.waitForPage(1);
        Assert.assertEquals(page.getCardNames(), first, "Browser Back should return to page 1");
    }

    @Test
    public void verifyLastPageShowsFirstPageButton() {
        MembersPage page = open();
        page.clickDiscoverMore();
        int last = page.getTotalPages();

        page.clickPager("page-last");
        page.waitForPage(last);
        Assert.assertTrue(page.isPresent("page-first"), "Last page → 'First page' shown");
        Assert.assertFalse(page.isPresent("page-last"), "Last page → no 'Last page' button");

        page.clickPager("page-first");
        page.waitForPage(1);
        Assert.assertEquals(page.getCurrentPage(), 1);
    }

    @Test
    public void verifyMemberCardOpensThatProfile() {
        MembersPage page = open();
        page.clickDiscoverMore();
        String card = page.getCardNames().get(3);
        page.openCard(3);
        Assert.assertEquals(page.getOpenProfileName(), card, "Modal should show the clicked member");
    }

    @Test
    public void verifyFiltersPanelHasDefaultFiltersAndInterests() {
        MembersPage page = open();
        page.clickDiscoverMore();
        page.openFilters();
        String panel = page.getFiltersPanelText();
        Assert.assertTrue(panel.contains("Default Filters Applied"), panel);
        Assert.assertTrue(panel.contains("Filter by Interest"), panel);
        // Defaults are applied before any search, so cards already carry a match %
        Assert.assertFalse(page.getMatchScores().isEmpty(), "Default filters should give each card a match %");
    }

    @Test
    public void verifySearchRanksBestMatchesFirst() {
        MembersPage page = open();
        page.clickDiscoverMore();
        page.openFilters();
        page.toggleInterest("Music");
        page.toggleInterest("Travel");
        page.setSmoking("NEVER");
        page.clickSearch();

        Assert.assertTrue(page.getCurrentUrl().contains("interests=Music%2CTravel")
                        || page.getCurrentUrl().contains("interests=Music,Travel"),
                "Applied filters should be in the URL: " + page.getCurrentUrl());
        List<Integer> scores = page.getMatchScores();
        Assert.assertEquals(scores.size(), page.getCardNames().size(), "Every card shows a match %");
        for (int i = 1; i < scores.size(); i++) {
            Assert.assertTrue(scores.get(i - 1) >= scores.get(i), "Not best-first: " + scores);
        }

        // Page 2 continues the order: its best is no better than page 1's worst
        int worstOnPage1 = scores.get(scores.size() - 1);
        page.clickPageNumber(2);
        Assert.assertTrue(page.getMatchScores().get(0) <= worstOnPage1, "Page 2 outranks page 1: " + page.getMatchScores());
    }

    @Test
    public void verifyFeaturedPageHasNoMessagesButton() {
        MembersPage page = open();
        Assert.assertFalse(page.featuredPageHasMessagesButton(), "/discover should not show the Messages button");
    }
}
