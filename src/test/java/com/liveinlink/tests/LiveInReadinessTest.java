package com.liveinlink.tests;

import com.liveinlink.base.BaseTest;
import com.liveinlink.pages.ProfileSetupPage;
import com.liveinlink.utils.ConfigEnum;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/** #36 live-in readiness: editable in Profile → Location, searchable in Discover → Advanced Search. */
public class LiveInReadinessTest extends BaseTest {

    private WebDriverWait w() { return new WebDriverWait(getDriver(), Duration.ofSeconds(10)); }

    private List<String> options(WebElement select) {
        return new Select(select).getOptions().stream().map(WebElement::getText).filter(t -> !t.startsWith("Choose")).toList();
    }

    @Test
    public void verifyProfileLocationStepHasLivingTogether() {
        setAuthToken(getDriver(), "x.y.bad");
        new ProfileSetupPage(getDriver()).loadEdit("location");
        WebElement box = w().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='profile-setup-livein']")));
        List<WebElement> selects = box.findElements(By.tagName("select"));
        Assert.assertEquals(options(selects.get(0)), List.of("Ready now", "Within 3 months", "Within 6 months", "Within a year", "Just exploring"));
        Assert.assertEquals(options(selects.get(1)).size(), 5, "rent ranges");
        Assert.assertEquals(box.findElement(By.tagName("input")).getAttribute("maxlength"), "100");
    }

    @Test
    public void verifyAdvancedSearchHasReadinessFilters() {
        setAuthToken(getDriver(), "x.y.bad");
        getDriver().get(ConfigEnum.valueOf(ConfigEnum.BASE_URL) + "/discover-hub?tab=advanced");
        WebElement moveIn = w().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='search-filter-moveInBy']")));
        Assert.assertEquals(options(moveIn), List.of("Any", "Ready now", "Within 3 months", "Within 6 months", "Within a year"),
                "'Just exploring' isn't a deadline, so it isn't a filter");
        Assert.assertTrue(getDriver().findElement(By.cssSelector("[data-testid='search-filter-liveInCity']")).isDisplayed());
    }
}
