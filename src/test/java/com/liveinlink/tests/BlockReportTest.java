package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.SafetyPanel;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Block & Report UI. Most tests use a token the server REJECTS, so nothing is ever blocked or reported:
 * they check the dialogs and that failures are shown. The full journey needs a real token
 * (-DAUTH_TOKEN_EXISTING_USER) and blocks then UNBLOCKS one seeded dev member.
 */
public class BlockReportTest extends BaseTest {

    private static final String SOME_MEMBER = "11111111-2222-3333-4444-555555555555"; // shape of a real id
    private static final String REJECTED = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1MDY4NmM1MC1lYzlhLTQxZDItOWJkMy1lYTgxNGVjNjE0YjAiLCJleHAiOjQxMDI0NDQ4MDB9.bad";

    private String base() { return ConfigEnum.valueOf(ConfigEnum.BASE_URL); }

    private SafetyPanel chatWith(String memberId) {
        setAuthToken(getDriver(), REJECTED);
        getDriver().get(base() + "/chat/" + memberId);
        SafetyPanel p = new SafetyPanel(getDriver());
        p.waitShown();
        return p;
    }

    private String realToken() {
        String t = System.getProperty("AUTH_TOKEN_EXISTING_USER");
        if (t == null || t.isBlank() || t.endsWith(".bad")) throw new SkipException("needs a real -DAUTH_TOKEN_EXISTING_USER");
        return t;
    }

    // A link to a non-member id (old demo ids like ?profile=4) shows "not available", never a fake profile or actions
    @Test
    public void verifyInvalidProfileLinkShowsNoActions() {
        setAuthToken(getDriver(), REJECTED);
        getDriver().get(base() + "/members?profile=4");
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='member-profile-unavailable']")));
        Assert.assertFalse(new SafetyPanel(getDriver()).isShown(), "no Block/Report for a non-member");
        Assert.assertTrue(getDriver().findElements(By.cssSelector("[data-testid='member-like']")).isEmpty(), "no Like for a non-member");
    }

    @Test
    public void verifyBlockDialogExplainsAndCancels() {
        SafetyPanel p = chatWith(SOME_MEMBER);
        p.openBlock();
        String text = p.blockDialogText();
        Assert.assertTrue(text.contains("won't see each other") && text.contains("unblock later"), text);
        p.cancelBlock();
        Assert.assertFalse(p.isBlockDialogOpen());
    }

    @Test
    public void verifyFailedBlockShowsErrorAndStays() {
        SafetyPanel p = chatWith(SOME_MEMBER);
        p.openBlock();
        p.confirmBlock();
        Assert.assertTrue(p.waitBlockError().contains("Couldn't block"));
        Assert.assertTrue(p.isBlockDialogOpen(), "Dialog stays open so they can retry");
    }

    @Test
    public void verifyReportNeedsReasonAndDefaultsToBlock() {
        SafetyPanel p = chatWith(SOME_MEMBER);
        p.openReport();
        Assert.assertEquals(p.reasonIds(), List.of("FAKE_PROFILE", "HARASSMENT", "INAPPROPRIATE_CONTENT",
                "SCAM_OR_MONEY", "UNDERAGE", "SAFETY_CONCERN", "OTHER"));
        Assert.assertFalse(p.isSubmitEnabled(), "No reason chosen yet");
        Assert.assertTrue(p.isAlsoBlockTicked(), "'Also block' is on by default");
        p.chooseReason("HARASSMENT");
        Assert.assertTrue(p.isSubmitEnabled());
    }

    @Test
    public void verifyReportDetailsAreCappedAt1000() {
        SafetyPanel p = chatWith(SOME_MEMBER);
        p.openReport();
        p.typeDetails("x".repeat(1010));
        Assert.assertEquals(p.detailsValue().length(), 1000, "textarea maxLength");
        Assert.assertEquals(p.counterText(), "1000/1000");
    }

    @Test
    public void verifyFailedReportShowsErrorAndKeepsText() {
        SafetyPanel p = chatWith(SOME_MEMBER);
        p.openReport();
        p.chooseReason("SCAM_OR_MONEY");
        p.typeDetails("asked me to send money");
        p.submitReport();
        Assert.assertTrue(p.waitReportError().contains("Couldn't send"));
        Assert.assertEquals(p.detailsValue(), "asked me to send money", "Typed details must not be lost");
    }

    @Test
    public void verifyMyAccountBlockedListHandlesLoadError() {
        setAuthToken(getDriver(), REJECTED);
        getDriver().get(base() + "/profile-hub?tab=myaccount");
        String err = new WebDriverWait(getDriver(), Duration.ofSeconds(10)).until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-testid='blocked-error']"))).getText();
        Assert.assertTrue(err.contains("Couldn't load"), err);
    }

    // Full journey with a REAL token: block a member from All Members → gone; unblock in My Account → back
    @Test
    public void verifyBlockHidesMemberAndUnblockRestores() {
        setAuthToken(getDriver(), realToken());
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(15));
        getDriver().get(base() + "/members/all");
        w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='all-members-card']")));
        String summaryBefore = getDriver().findElement(By.cssSelector("[data-testid='all-members-summary']")).getText();
        getDriver().findElements(By.cssSelector("[data-testid='all-members-card']")).get(0).click();
        String name = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='member-profile-name']")))
                .getText().split(",")[0];

        SafetyPanel p = new SafetyPanel(getDriver());
        p.openBlock();
        p.confirmBlock();
        Assert.assertTrue(p.waitDone().contains("is blocked"));
        w.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-testid='member-profile-name']")));
        w.until(d -> !d.findElement(By.cssSelector("[data-testid='all-members-summary']")).getText().equals(summaryBefore));

        getDriver().get(base() + "/profile-hub?tab=myaccount");
        w.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("[data-testid='blocked-members']"), name));
        getDriver().findElements(By.cssSelector("[data-testid='blocked-row']")).stream()
                .filter(r -> r.getText().contains(name)).findFirst().orElseThrow()
                .findElement(By.cssSelector("[data-testid='blocked-unblock']")).click();
        w.until(d -> d.findElements(By.cssSelector("[data-testid='blocked-row']")).stream().noneMatch(r -> r.getText().contains(name)));
    }
}
