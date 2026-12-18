package com.spicejet;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Books a one-way flight Mumbai (BOM) -> Pune (PNQ) on 5 Jan 2027.
 **/

public class SpiceJetFlightBooking {

    // ---- Test data ----
    private static final String FROM = "BOM";
    private static final String TO = "PNQ";
    private static final int DAY = 5;
    private static final int MONTH = 1;   // January
    private static final int YEAR = 2027;

    private static final String TITLE = "MR";
    private static final String FIRST_NAME = "Test";
    private static final String LAST_NAME = "Passenger";
    private static final String PHONE = "9999999999";
    private static final String EMAIL = "test@example.com";

    public static void main(String[] args) throws InterruptedException {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--disable-notifications");
        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        try {
            driver.get("https://book.spicejet.com/Login.aspx");

            // 1. One-way trip
            WebElement oneWay = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[type='radio'][value='OneWay']")));
            jsClick(driver, oneWay);

            // 2. From: Mumbai
            By fromLocator = By.cssSelector(
                    "select#ControlGroupSearchView_AvailabilitySearchInputSearchVieworiginStation1");
            WebElement fromEl = wait.until(ExpectedConditions.visibilityOfElementLocated(fromLocator));
            new Select(fromEl).selectByValue(FROM);

            // 3. To: Pune (list is rebuilt after origin is chosen, so wait for the option)
            By toLocator = By.cssSelector(
                    "select#ControlGroupSearchView_AvailabilitySearchInputSearchViewdestinationStation1");
            WebElement toEl = wait.until(ExpectedConditions.visibilityOfElementLocated(toLocator));
            wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(
                    toEl, By.cssSelector("option[value='" + TO + "']")));
            new Select(toEl).selectByValue(TO);

            // 4. Date picker: open it, navigate to Jan 2027, click day 5
            WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("input[id*='date_picker_id_1'], input[id*='DepartureDate']")));
            dateInput.click();
            selectDate(driver, wait, DAY, MONTH, YEAR);

            // 5. Passengers: 1 adult (default), then search
            WebElement searchBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("input[id$='ButtonSubmit'], input[id*='SearchView_ButtonSubmit']")));
            searchBtn.click();

            // 6. Flight selection: pick the first available fare
            WebElement firstFare = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[type='radio'][name*='market1']")));
            jsClick(driver, firstFare);

            WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("input[id*='ControlGroupSelectView_ButtonSubmit'], input[id$='ButtonSubmit']")));
            continueBtn.click();

            // 7. Passenger details
            WebElement titleEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("select[id*='DropDownListTitle']")));
            new Select(titleEl).selectByValue(TITLE);

            driver.findElement(By.cssSelector("input[id*='TextBoxFirstName']")).sendKeys(FIRST_NAME);
            driver.findElement(By.cssSelector("input[id*='TextBoxLastName']")).sendKeys(LAST_NAME);
            driver.findElement(By.cssSelector("input[id*='TextBoxWorkPhone'], input[id*='HomePhone']"))
                    .sendKeys(PHONE);
            driver.findElement(By.cssSelector("input[id*='TextBoxEmailAddress']")).sendKeys(EMAIL);

            driver.findElement(By.cssSelector("input[id*='CONTROLGROUPPASSENGER_ButtonSubmit'], "
                    + "input[id$='ButtonSubmit']")).click();

            // Stop here: add-ons / payment should be completed manually.
            System.out.println("Reached next step: " + driver.getCurrentUrl());
            Thread.sleep(10000); // keep browser open briefly so you can inspect it

        } finally {
            driver.quit();
        }
    }

    /**
     * Navigates the jQuery UI datepicker to the target month/year and clicks the day.
     */
    private static void selectDate(WebDriver driver, WebDriverWait wait, int day, int month, int year) {
        // jQuery UI cells carry data-month (0-based) and data-year attributes
        By dayCell = By.xpath("//td[@data-month='" + (month - 1) + "' and @data-year='" + year + "']"
                + "/a[normalize-space()='" + day + "']");

        for (int i = 0; i < 12; i++) { // max 12 clicks forward
            if (!driver.findElements(dayCell).isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(dayCell)).click();
                return;
            }
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".ui-datepicker-next, a[title='Next']"))).click();
        }
        throw new IllegalStateException("Could not find " + day + "/" + month + "/" + year + " in datepicker");
    }

    private static void jsClick(WebDriver driver, WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }
}

