package com.liveinlink.utils.seleniumUtils;

import com.liveinlink.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class DropdownUtils {
    WebDriver driver;
    DropdownUtils(WebDriver driver){
        this.driver = driver;
    }

    public static DropdownUtils getInstance(WebDriver driver) {
        return new DropdownUtils(driver);
    }

//    public void selectFromDropdown(WebElement element, String selectOrDelect, String byVisibleTextOrByValueOrByIndex){
//        Select select = new Select(element);
//        if(selectOrDelect.equalsIgnoreCase("select")){
//            switch (byVisibleTextOrByValueOrByIndex.trim().toLowerCase()){
//                case "byVisibleText":{
//                    select.vi
//                }
//            }
//        }
//    }


}
