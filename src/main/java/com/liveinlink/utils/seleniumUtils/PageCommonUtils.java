package com.liveinlink.utils.seleniumUtils;

import com.liveinlink.enums.LogLevelEnum;
import com.liveinlink.utils.ReportUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;

import java.util.List;

public class PageCommonUtils {
    WebDriver driver;
    PageCommonUtils(WebDriver driver){
        this.driver = driver;
    }

    public static PageCommonUtils getInstance(WebDriver driver) {
        return new PageCommonUtils(driver);
    }

    public WebElement createWebElementByLocator(String locatorType, String locatorValue){
        WebElement element = null;
        try{
            switch(locatorType.trim().toLowerCase()){
                case "xpath": {
                  element:  driver.findElement(By.xpath(locatorValue));
                }

                case "css selector": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "id": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "link text": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "name": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "partial link text": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "tag name": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }

                case "class name": {
                    element:  driver.findElement(By.xpath(locatorValue));
                }
            }
            return element;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<WebElement> createWebElementsByLocator(String locatorType, String locatorValue){
        List<WebElement> webElements = List.of();
        try{
            switch(locatorType.trim().toLowerCase()){
                case "xpath": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "css selector": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "id": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "link text": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "name": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "partial link text": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "tag name": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }

                case "class name": {
                    element:  driver.findElements(By.xpath(locatorValue));
                }
            }
            return webElements;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void click(String locatorType, String locatorValue, String elementName){
        try {
            WebElement element = createWebElementByLocator(locatorType, locatorValue);
            element.click();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void senKeys(String locatorType, String locatorValue, String inputValue, String inputElementName){
        try{
            WebElement element = createWebElementByLocator(locatorType, locatorValue);
            element.sendKeys(inputValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clear(String locatorType, String locatorValue, String inputValue, String inputElementName){
        try{
            WebElement element = createWebElementByLocator(locatorType, locatorValue);
            element.clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clearAndSendKeys(String locatorType, String locatorValue, String inputValue, String inputElementName){
        try{
            WebElement element = createWebElementByLocator(locatorType, locatorValue);
            element.clear();
            element.sendKeys(inputValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public WebElement createRelativeWebElementByLocator(WebElement mainElement, By relativeValue, String position) {

        WebElement targetElement = null;
        try {
            switch (position.trim().toLowerCase()) {
                case "to_right_of": {
                    targetElement = driver.findElement(RelativeLocator.with(relativeValue).toRightOf(mainElement));
                    break;
                }
                case "to_left_of": {
                    targetElement = driver.findElement(RelativeLocator.with(relativeValue).toLeftOf(mainElement));
                    break;
                }
                case "below": {
                    targetElement = driver.findElement(RelativeLocator.with(relativeValue).below(mainElement));
                    break;
                }
                case "above": {
                    targetElement = driver.findElement(RelativeLocator.with(relativeValue).above(mainElement));
                    break;
                }
                case "near": {
                    targetElement = driver.findElement(RelativeLocator.with(relativeValue).near(mainElement));
                    break;
                }
                default: {
                    break;
                }
            }
            return targetElement;
        } catch (Exception e) {
            String stepDescription = "Unable to locate element due to exception - " + e.getClass().getSimpleName() + ".";
            throw e;
        }
    }
    
    
    
    
    
}
