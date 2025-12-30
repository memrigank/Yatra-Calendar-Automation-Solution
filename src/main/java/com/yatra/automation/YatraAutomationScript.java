package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {
		WebDriver driver = initiateDriver();
		WebDriverWait wdWait=waitAndGetURL(driver);
		checkAndClosePopUp(wdWait);
		clickDepartureCalendar(wdWait);
		int currentMonthLowestPrice = getLowestPriceOfMonthFromCalendar(0,wdWait);
		int nextMonthLowestPrice = getLowestPriceOfMonthFromCalendar(1,wdWait);
		System.out.println("The lowest price for current month is "+ currentMonthLowestPrice);
		System.out.println("The lowest price for next month is "+ nextMonthLowestPrice);
		checkTheLowestPrice(currentMonthLowestPrice, nextMonthLowestPrice, wdWait);
	}

	public static WebDriver initiateDriver() {
		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable-notifications");
		WebDriver wd = new ChromeDriver(chromeOptions);
		return wd;
	}

	public static WebDriverWait waitAndGetURL(WebDriver wd) {
		WebDriverWait wdWait = new WebDriverWait(wd, Duration.ofSeconds(10));
		wd.get("https://www.yatra.com/");
		wd.manage().window().maximize();
		return wdWait;
	}

	public static int getLowestPriceOfMonthFromCalendar(int index, WebDriverWait wdWait) throws InterruptedException {
		By calendarLocator = By.xpath("//div[@class='react-datepicker__month-container']");  
		List<WebElement> listOfWebElements = wdWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarLocator));
		WebElement monthDatesList = listOfWebElements.get(index);
		By allPrices = By.xpath(".//span[contains(@class,'custom-day-content')]");
		int lowestPrice = Integer.MAX_VALUE;
		List<WebElement> pricesOfMonth = monthDatesList.findElements(allPrices);
		Thread.sleep(3000);
		for(WebElement prices: pricesOfMonth) {
			String priceValue = prices.getText();
			if(priceValue.length()>0) {
				priceValue = priceValue.replaceAll("[^0-9]","");
				int priceVal = Integer.parseInt(priceValue);
				if(priceVal<lowestPrice) {
					lowestPrice=priceVal;
				}		
			}
		} 
		return lowestPrice;
	}

	public static String getLowestPriceDayOfMonth(int index, WebDriverWait wdWait) {
		By calendarLocator = By.xpath("//div[@class='react-datepicker__month-container']");  
		List<WebElement> listOfWebElements = wdWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarLocator));
		WebElement monthDatesList = listOfWebElements.get(index);
		By allPrices = By.xpath(".//span[contains(@class,'custom-day-content')]");
		int lowestPrice = Integer.MAX_VALUE;
		WebElement lowestPricesDay = null; 
		WebElement lowestPriceDetails=null;
		List<WebElement> pricesOfMonthA = monthDatesList.findElements(allPrices);
		for(WebElement prices: pricesOfMonthA) {
			String priceValue = prices.getText();
			if(priceValue.length()>0) {
				priceValue = priceValue.replaceAll("[^0-9]","");
				int priceVal = Integer.parseInt(priceValue);
				if(priceVal<lowestPrice) {
					lowestPrice=priceVal;
					lowestPricesDay=prices;
				}		
			}
		} 
		lowestPriceDetails = lowestPricesDay.findElement(By.xpath((".//../..")));
		return lowestPriceDetails.getAttribute("aria-label");
	}

	public static void clickDepartureCalendar(WebDriverWait wdWait) {
		By departureDateButtonLocator = By.xpath("//div[@aria-label='Departure Date inputbox' and @role='button']");
		WebElement departureDateButton = wdWait.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();
	}
	
	public static void checkAndClosePopUp(WebDriverWait wait) {
		try {
		By popUp = By.xpath("(//div[contains(@class,'style_popup')])[1]");
		WebElement popUpPage = wait.until(ExpectedConditions.elementToBeClickable(popUp));
		WebElement crossButton = popUpPage.findElement(By.xpath(".//img[@alt='cross']"));
		crossButton.click();
		}catch (Exception e) {
			System.err.print("We haven't found the pop up");
		}
	}
	
	public static void checkTheLowestPrice(int currentMonthLowestPrice, int nextMonthLowestPrice, WebDriverWait wdWait) {
		if(nextMonthLowestPrice<currentMonthLowestPrice) {
			System.out.println(" The Lowest Fare is: "+ nextMonthLowestPrice + " and you may "+ getLowestPriceDayOfMonth(1, wdWait));
		} else if(nextMonthLowestPrice==currentMonthLowestPrice) {
			System.out.println("Fares for both the months have equal lowest Values, Choose anyone!");
		} else {
			System.out.println(" The Lowest Fare is: "+ currentMonthLowestPrice + " and you may "+ getLowestPriceDayOfMonth(0, wdWait));
		}
	}

}

