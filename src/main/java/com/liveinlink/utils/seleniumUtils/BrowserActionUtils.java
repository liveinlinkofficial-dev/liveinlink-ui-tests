package com.liveinlink.utils.seleniumUtils;

import com.liveinlink.utils.WaitUtils;
import org.openqa.selenium.WebDriver;

public class BrowserActionUtils {
    WebDriver driver;
    BrowserActionUtils(WebDriver driver){
        this.driver = driver;
    }

    public static BrowserActionUtils getInstance(WebDriver driver) {
        return new BrowserActionUtils(driver);
    }

    public void navigateToUrl(String url){
        try{
            driver.navigate().to(url);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void navigateBack(){
        try{
           driver.navigate().back();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void navigateForward(){
        try{
            driver.navigate().forward();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void navigateRefresh(){
        try{
            driver.navigate().refresh();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getTitle(){
        try{
            return driver.getTitle();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



}
