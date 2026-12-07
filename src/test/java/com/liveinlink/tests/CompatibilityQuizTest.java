package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.CompatibilityQuizPage;
import com.liveinlink.pages.MatchesPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Compatibility Quiz → "Save & Find Matches" → /matches ranked by answers.
 * The journey test needs a REAL token (-DAUTH_TOKEN_EXISTING_USER=<jwt>) because answers are saved
 * via POST /compatibility/answers. It relies on DataSeeder's answers for Priya (test user 2).
 */
public class CompatibilityQuizTest extends BaseTest {

    private void login() {
        String token = System.getProperty("AUTH_TOKEN_EXISTING_USER",
                linkedHashMapAuthAccountData.get("AUTH_TOKEN_EXISTING_USER"));
        if (token == null || token.isBlank()) {
            throw new SkipException("AUTH_TOKEN_EXISTING_USER not set (-D property or config.properties)");
        }
        setAuthToken(getDriver(), token);
    }

    @Test
    public void verifySaveAndFindMatchesShowsRankedMatches() {
        login();
        requireAccountSees("FEMALE", "compares with Priya (a woman)");
        // 2026-11-26: the account's real answers are saved first and put back at the end (this test used to wipe them)
        String saved = apiGetFromBrowser("/compatibility/answers");
        String savedAnswers = saved.isBlank() ? "{}" : saved;
        try {
        // Start from "nothing saved": saved answers in other topics would change Priya's score
        Assert.assertEquals(apiFromBrowser(getDriver(), "POST", "/compatibility/answers", "{\"answers\":{}}"), 200L);
        CompatibilityQuizPage quiz = new CompatibilityQuizPage(getDriver()).load();
        Assert.assertFalse(quiz.isSummaryShown(), "No saved answers → category screen, not summary");

        // Only "Financial & Future" (4 topics) to keep the journey short
        quiz.deselectCategory("Living Together");
        quiz.deselectCategory("Relationship & Social");
        quiz.deselectCategory("Lifestyle & Growth");
        quiz.startQuiz();
        Assert.assertEquals(quiz.getTopicTitle(), "Money Management");

        // Same options as Priya's seeded answers → 4 of 4 shared aspects match
        quiz.selectOption("Split 50/50 equally");
        quiz.selectOption("Joint account for shared expenses");
        quiz.selectOption("Discuss before spending ₹5,000+");
        quiz.selectOption("Share all bank statements monthly");
        quiz.nextTopic();   // → Spending & Investment Habits
        quiz.skipTopic();   // → Future Plans
        quiz.skipTopic();   // → Emergency Planning
        quiz.nextTopic();   // "See Summary →"

        quiz.clickSaveAndFindMatches();

        MatchesPage matches = new MatchesPage(getDriver());
        Assert.assertTrue(matches.waitForMatchesUrl(),
                "Save & Find Matches should open /matches, but URL was: " + matches.getCurrentUrl());
        Assert.assertEquals(matches.getScoreFor("Priya Sharma"), "100%",
                "Priya answered all 4 Money Management aspects the same way");
        } finally {
            apiFromBrowser(getDriver(), "POST", "/compatibility/answers", savedAnswers.trim().startsWith("{\"answers\"")
                    ? savedAnswers : "{\"answers\":" + savedAnswers + "}");
        }
    }

    // Coming back (e.g. from the Dashboard link) shows saved answers, and Edit keeps them selected
    @Test
    public void verifySavedAnswersOpenOnSummaryAndStaySelectedWhenEditing() {
        login();
        Assert.assertEquals(apiFromBrowser(getDriver(), "POST", "/compatibility/answers",
                "{\"answers\":{\"money_management\":{\"Rent & Utilities\":\"Split by income proportion\"}}}"), 200L);

        CompatibilityQuizPage quiz = new CompatibilityQuizPage(getDriver()).load();
        Assert.assertTrue(quiz.isSummaryShown(), "Saved answers → open on the summary, not a blank quiz");

        quiz.clickEditAnswers();
        quiz.deselectCategory("Living Together");
        quiz.deselectCategory("Relationship & Social");
        quiz.deselectCategory("Lifestyle & Growth");
        quiz.startQuiz();
        Assert.assertEquals(quiz.getTopicTitle(), "Money Management");
        Assert.assertTrue(quiz.isOptionSelected("Split by income proportion"), "Saved choice should be pre-selected");
        Assert.assertFalse(quiz.isOptionSelected("Split 50/50 equally"), "Other options stay unselected");
    }

    // Runs with any invalid token: backend answers 403 → clear message, no fake matches
    @Test
    public void verifyMatchesPageShowsSessionExpiredWithInvalidToken() {
        setAuthToken(getDriver(), "invalid-token-for-test");
        MatchesPage matches = new MatchesPage(getDriver()).load();
        Assert.assertTrue(matches.getErrorText().contains("session has expired"),
                "Expected session-expired message, got: " + matches.getErrorText());
    }
}
