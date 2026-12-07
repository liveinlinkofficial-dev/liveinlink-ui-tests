package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Requested 2026-11-16: LiveInLink logo alone on the top row (left), link/buttons on the row BELOW it,
 * never squeezed into the same row. Checked at desktop and real phone widths.
 */
public class PageHeaderTest extends BaseTest {

    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI1MDY4NmM1MC1lYzlhLTQxZDItOWJkMy1lYTgxNGVjNjE0YjAiLCJleHAiOjQxMDI0NDQ4MDB9.bad";

    @DataProvider(name = "pages")
    public Object[][] pages() {
        String[] paths = {"/members", "/members/all", "/matches", "/pricing", "/terms", "/privacy"};
        int[] widths = {1280, 390};
        Object[][] out = new Object[paths.length * widths.length][];
        int i = 0;
        for (String p : paths) for (int w : widths) out[i++] = new Object[]{p, w};
        return out;
    }

    private static boolean overlaps(Rectangle a, Rectangle b) {
        return a.x < b.x + b.width && b.x < a.x + a.width && a.y < b.y + b.height && b.y < a.y + a.height;
    }

    @Test(dataProvider = "pages")
    public void verifyLogoOnTopRowAndLinksBelow(String path, int width) {
        setViewport(width, 800);
        setAuthToken(getDriver(), TOKEN);
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + path);
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
        WebElement brand = w.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='page-header-brand'] [data-testid='brand-logo']")));
        WebElement actions = getDriver().findElement(By.cssSelector("[data-testid='page-header-actions']"));
        waitForAnimations();

        Rectangle logo = brand.getRect();
        List<WebElement> buttons = actions.findElements(By.cssSelector("button, a"));
        Assert.assertFalse(buttons.isEmpty(), path + ": link row should have buttons");
        for (WebElement b : buttons) {
            Rectangle r = b.getRect();
            Assert.assertTrue(r.y >= logo.y + logo.height, path + " @" + width + ": '" + b.getText() + "' must sit below the logo");
            Assert.assertFalse(overlaps(r, logo), path + " @" + width + ": '" + b.getText() + "' overlaps the logo");
        }
        // Logo on the left: no button starts further left than the logo
        int leftmostButton = buttons.stream().mapToInt(b -> b.getRect().x).min().orElse(Integer.MAX_VALUE);
        Assert.assertTrue(logo.x <= leftmostButton + 2, path + " @" + width + ": logo should be left-aligned (logo x=" + logo.x + ")");
        Boolean sideScroll = (Boolean) ((JavascriptExecutor) getDriver()).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
        Assert.assertFalse(sideScroll, path + " @" + width + ": page scrolls sideways");
    }
}
