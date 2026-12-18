package com.spicejet;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class SpiceJetCalenderAutomation {
    public static void main(String[] args) {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get("https://book.spicejet.com/Login.aspx");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            By oneWayLocator = By.cssSelector("input#ControlGroupSearchView_AvailabilitySearchInputSearchView_OneWay");
            WebElement oneWayElement = wait.until(ExpectedConditions.visibilityOfElementLocated(oneWayLocator));
            oneWayElement.click();

            By fromTabLocator = By.cssSelector("select#ControlGroupSearchView_AvailabilitySearchInputSearchVieworiginStation1");
            WebElement departureCitySelect = wait.until(ExpectedConditions.visibilityOfElementLocated(fromTabLocator));
            Select fromCityList = new Select(departureCitySelect);
            fromCityList.selectByVisibleText("Mumbai (BOM)");
            By fromCitySelectLocator = By.xpath("//div[@id=\"dropdownGroup1\"]//a[@value=\"BOM\"]");
            WebElement citySelectElement = wait.until(ExpectedConditions.visibilityOfElementLocated(fromCitySelectLocator));
            citySelectElement.click();

            By toTabLocator = By.cssSelector("select#ControlGroupSearchView_AvailabilitySearchInputSearchViewdestinationStation1");
            WebElement arrivalCitySelect = wait.until(ExpectedConditions.visibilityOfElementLocated(toTabLocator));
            wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(arrivalCitySelect, By.xpath("//div[@id=\"dropdownGroup1\"]//a[@value=\"PNQ\"]")));
            Select toCityList = new Select(arrivalCitySelect);
            toCityList.selectByVisibleText("Pune (PNQ)");
//            By toCitySelectLocator = By.xpath("//a[normalize-space()='Pune (PNQ)']");
//            WebElement toCitySelectElement = wait.until(ExpectedConditions.visibilityOfElementLocated(toCitySelectLocator));
//            toCitySelectElement.click();

            LocalDate localDate = LocalDate.now();
            System.out.println("Current Month "+localDate);
            localDate=localDate.plusMonths(3);
            System.out.println("After 3 month "+localDate);
            System.out.println("Display Month "+localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
            System.out.println("Display Month "+localDate.getYear());



        } finally {
            driver.quit();
        }

    }
}
