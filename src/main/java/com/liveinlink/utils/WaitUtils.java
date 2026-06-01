package com.liveinlink.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;


public class WaitUtils {

    private static WaitUtils instance;
    private final WebDriver driver;
    private WebDriverWait wait;
    FluentWait<WebDriver> fluentWait;

    private WaitUtils(WebDriver driver) {
        this.driver = driver;
    }

    public static WaitUtils getInstance(WebDriver driver) {
        return new WaitUtils(driver);
    }

    public void waitForPageReadyState() {
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                (ExpectedCondition<Boolean>) wd ->
                        ((JavascriptExecutor) wd)
                                .executeScript("return document.readyState")
                                .equals("complete")
        );
    }

    public void applyStaticWait(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public WebElement waitForVisibilityOfElementLocated(By locator, int timeInSeconds){
            wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
            WebElement element = null;
        try{
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebElement elementToBeClickable(By locator, int timeInSecond){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSecond));
        WebElement element = null;
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public WebElement elementToBeClickable(WebElement element, int timeInSeconds){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
        try {
           return wait.until(ExpectedConditions.elementToBeClickable(element));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebElement presenceOfElementLocated(By locator, int timeInSeconds){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
        try {
                return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//    public List<WebElement> presenceOfAllElementsLocatedBy(By locator){
//        List<Element> elementList = List.of(WebElement);
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }

    public boolean invisibilityOfElementLocated(By locator, int timeInSeconds){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
        boolean isInvisible = false;
        try {
           return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean invisibilityOf(WebElement element, int timeInSeconds){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
        boolean isInvisible = false;
        try {
            return wait.until(ExpectedConditions.invisibilityOf(element));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean textToBePresentInElement(WebElement element, String text, int timeInSeconds){
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeInSeconds));
        boolean isTextPresent = false;
        try {
              return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//    public boolean textToBePresentInElement(WebElement element, String text){
//        boolean isTextPresent = false;
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public Alert alertIsPresent(){
//
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public WebDriver frameToBeAvailableAndSwitchToIt(String nameOrId){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public WebDriver frameToBeAvailableAndSwitchToIt(By locator){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public boolean numberOfWindowsToBe(int numberOfWindow){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public boolean urlContains(String fraction){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public boolean titleContains(String title){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public WebElement visibilityOf(){
//        try {
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }


    public WebElement visibilityOfElementLocated(By locator){
        fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(20))
                .pollingEvery(Duration.ofSeconds(2))
                .ignoring(NoSuchElementException.class);
        try {
            return fluentWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebElement elementToBeClickable(By locator){
        fluentWait = new FluentWait<>(driver).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofSeconds(2)).ignoring(NoSuchElementException.class);
        try {
              return fluentWait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean invisibilityOfElementLocated(By locator){
        fluentWait = new FluentWait<>(driver).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofSeconds(2)).ignoring(NoSuchElementException.class);
        try {
              return fluentWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebElement presenceOfElementLocated(By locator){
        fluentWait = new FluentWait<>(driver).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofSeconds(2)).ignoring(NoSuchElementException.class);
        try {
                return fluentWait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebDriver frameToBeAvailableAndSwitchToIt(By locator){
        fluentWait = new FluentWait<>(driver).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofSeconds(2)).ignoring(NoSuchElementException.class);
        try {
                return fluentWait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}