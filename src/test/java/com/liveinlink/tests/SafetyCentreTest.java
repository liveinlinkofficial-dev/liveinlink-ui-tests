package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/** #39 Safety Centre and #40/#41 privacy settings (offline checks: the server rejects the fake login). */
public class SafetyCentreTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }
    private By id(String t) { return By.cssSelector("[data-testid='" + t + "']"); }

    private void open(String path) {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
    }

    @Test
    public void verifySafetyCentreContent() {
        open("/safety");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("safety-share")));
        Assert.assertEquals(getDriver().findElements(id("safety-section")).size(), 3);
        List<String> tels = getDriver().findElements(id("safety-helpline")).stream().map(e -> e.getAttribute("href")).toList();
        Assert.assertEquals(tels, List.of("tel:112", "tel:181", "tel:1930"));
    }

    @Test
    public void verifyShareMessageUpdatesAndLinksToWhatsApp() {
        open("/safety");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("share-name"))).sendKeys("Priya");
        getDriver().findElement(id("share-place")).sendKeys("Cafe, MG Road");
        getDriver().findElement(id("share-checkin")).sendKeys("9 pm");
        String preview = getDriver().findElement(id("share-preview")).getText();
        Assert.assertTrue(preview.startsWith("Hi! I'm meeting Priya (from LiveInLink) at Cafe, MG Road"), preview);
        Assert.assertTrue(preview.contains("by 9 pm"), preview);
        String href = getDriver().findElement(id("share-whatsapp")).getAttribute("href");
        Assert.assertTrue(href.startsWith("https://wa.me/?text="), href);
        String decoded = java.net.URLDecoder.decode(href.substring("https://wa.me/?text=".length()), java.nio.charset.StandardCharsets.UTF_8);
        Assert.assertEquals(decoded, preview, "WhatsApp gets exactly the message shown");
    }

    @Test
    public void verifySafetyCentreFitsPhone() {
        setViewport(375, 800);
        open("/safety");
        w().until(ExpectedConditions.visibilityOfElementLocated(id("safety-share")));
        Boolean side = (Boolean) ((JavascriptExecutor) getDriver()).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
        Assert.assertFalse(side, "no sideways scroll on a phone");
    }

    // The switches used to be fake. Now a failed save must flip back and say so.
    @Test
    public void verifyPrivacySwitchRevertsWhenSaveFails() {
        open("/profile-hub?tab=myaccount");
        WebElement inc = w().until(ExpectedConditions.elementToBeClickable(id("privacy-incognito")));
        String before = inc.getAttribute("aria-checked");
        inc.click();
        Assert.assertTrue(w().until(ExpectedConditions.visibilityOfElementLocated(id("privacy-status"))).getText().contains("Couldn't save"));
        Assert.assertEquals(getDriver().findElement(id("privacy-incognito")).getAttribute("aria-checked"), before, "reverted");
        List<String> opts = new Select(getDriver().findElement(id("privacy-messagePolicy"))).getOptions().stream().map(WebElement::getText).toList();
        Assert.assertEquals(opts, List.of("Everyone", "Only people I've liked", "Only mutual matches"));
        Assert.assertTrue(getDriver().findElements(id("privacy-showLastSeen")).isEmpty(), "old fake switch removed");
    }
}
