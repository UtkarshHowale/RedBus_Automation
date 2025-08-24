package com.ui.redbus;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class RedBusAutomationScript {

    private static WebDriver wd;
    private static WebDriverWait wait;

    public static void main(String[] args) {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disabled-notifications");
        wd = new ChromeDriver(options);
        wait = new WebDriverWait(wd, Duration.ofSeconds(30L));
        JavascriptExecutor js = (JavascriptExecutor) wd;
        wd.get("https://www.redbus.in/");

        By sourceDestinationLocator = By.xpath("//div[contains(@class, 'srcDestWrapper') and @role='button']");
        WebElement sourceDestinationElement = wait.until(ExpectedConditions.visibilityOfElementLocated(sourceDestinationLocator));
        sourceDestinationElement.click();

        selectDestination("Mumbai", "Mumbai");
        selectDestination("Pune", "Pune");

        By searchButtonLocator = By.xpath("//button[contains(@class, 'searchButtonWrapper')]");
        WebElement searchButton = wait.until(ExpectedConditions.visibilityOfElementLocated(searchButtonLocator));
        searchButton.click();

        By filterPrimoBusLocator = By.xpath("//div[contains(@aria-label, 'Primo Bus')]");
        WebElement selectPrimoBusFilter = wait.until(ExpectedConditions.visibilityOfElementLocated(filterPrimoBusLocator));
        selectPrimoBusFilter.click();

        By filterSleeperBusLocator = By.xpath("//div[contains(@aria-label, 'SLEEPER')]");
        WebElement selectSeaterBusFilter = wait.until(ExpectedConditions.visibilityOfElementLocated(filterSleeperBusLocator));
        selectSeaterBusFilter.click();

        By numberOfBusesLocator = By.xpath("//span[contains(@class, 'subtitle')]");
        WebElement numberOfBusesFound = null;

        if (wait.until(ExpectedConditions.textToBePresentInElementLocated(numberOfBusesLocator, "buses"))) {

            numberOfBusesFound = wait.until(ExpectedConditions.visibilityOfElementLocated(numberOfBusesLocator));
        }

        System.out.println("Total number of buse available: " + numberOfBusesFound.getText());

        By busDetailsContainerLocator = By.xpath("//li[contains(@class, 'tupleWrapper')]");

        while (true){

            List<WebElement> busDetailsContainer = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(busDetailsContainerLocator));

            List <WebElement> endListTextElement = wd.findElements(By.xpath("//span[contains(text(), 'End of list')]"));

            if (!endListTextElement.isEmpty()){

                break;
            }

            js.executeScript("arguments[0].scrollIntoView({behavior:'smooth'})", busDetailsContainer.get(busDetailsContainer.size() - 3));
        }
        List<WebElement> busDetailsContainer = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(busDetailsContainerLocator));

        By busNamesLocator = By.xpath(".//div[contains(@class, 'travelsName')]");
        By busPriceLocator = By.xpath("//p[contains(@class, 'finalFare')]");

        for (WebElement getBusNames : busDetailsContainer){

            String busNames = getBusNames.findElement(busNamesLocator).getText();
            String busPrice = getBusNames.findElement(busPriceLocator).getText();
            System.out.println(busNames + " --> " + busPrice);
        }

        System.out.println("Total number of buses found: " + busDetailsContainer.size());

    }

    private static void selectDestination(String enterCityName, String expectedCityName) {

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class,'searchSuggestionWrapper')]")));

        WebElement enterDestination = wd.switchTo().activeElement();
        enterDestination.sendKeys(enterCityName);

        By searchCategoryLocator = By.xpath("//div[contains(@class,'searchCategory')]");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(searchCategoryLocator, 1));
        List<WebElement> searchSuggestionCategories = wait.until((ExpectedConditions.numberOfElementsToBeMoreThan(searchCategoryLocator, 1)));
        System.out.println(searchSuggestionCategories.size());

        WebElement selectDestinationFromCategory = searchSuggestionCategories.get(0);

        By searchResultLocator = By.xpath(".//div[contains(@class,'listHeader')]");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(searchResultLocator));

        List<WebElement> destinationList = selectDestinationFromCategory.findElements(searchResultLocator);

        for (WebElement destination : destinationList) {

            if (destination.getText().equalsIgnoreCase(expectedCityName)) {

                destination.click();
                break;
            }
        }
    }
}