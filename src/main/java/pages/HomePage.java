package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.Log;
import org.apache.logging.log4j.Logger;


import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class HomePage {

    private static final Logger logger = Log.get(HomePage.class);

    WebDriver driver;
    Actions action;
    WebDriverWait wait;
    private JavascriptExecutor js;

    @FindBy(xpath = "//input[@placeholder='Search for a city...']")
    private WebElement locInput;

    @FindBy(xpath = "//input[@placeholder='Find your service']")
    private WebElement searchBar;

    private final By items = By.xpath("//li[contains(., 'Car Transport')] | //div[contains(@class, 'results')]//div[contains(text(), 'Car Transport')]");
    private final By ser = By.xpath("//div[@class='flex flex-col space-y-1.5 md:space-y-2 w-2/3']");

    @FindBy(xpath = "//li[contains(text(),'Reviews')]")
    private WebElement reviews;

    public HomePage(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver, this);
        this.action = new Actions(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 10)));
        this.js = (JavascriptExecutor) driver;

        logger.info("HomePage initialized (explicitWait={}s)",ConfigReader.getInt("explicit.wait.seconds", 10));
    }


    public String setLocation(String location){
        logger.info("Setting location to: {}", location);

        By suggestionBox = By.xpath("//li[contains(., '" + location + "')]");
        locInput.click();
        locInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        locInput.sendKeys(location);

        WebElement finalChoice = wait.until(ExpectedConditions.visibilityOfElementLocated(suggestionBox));
        action.moveToElement(finalChoice).click().perform();

        String value=locInput.getAttribute("value");

        logger.info("Location selected → input value now: {}", value);
        return value;
    }


    public String search(String input) throws InterruptedException {
        logger.info("Searching for service: {}", input);

        wait.until(ExpectedConditions.elementToBeClickable(searchBar));
        searchBar.click();
        searchBar.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        searchBar.sendKeys(input);

        String ans = searchBar.getAttribute("value");
        logger.info("Service typed in search box: {}", ans);

        Thread.sleep(1200);


        By suggestion = By.xpath("//*[self::li or self::div][contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" +
                input.toLowerCase() + "')]");
        WebElement choice = wait.until(ExpectedConditions.visibilityOfElementLocated(suggestion));
        action.moveToElement(choice).click().perform();
        logger.info("Clicked on a relevant suggestion for: {}", input);

        Thread.sleep(300);
        return ans;
    }

    public void sort(String metric) throws InterruptedException {
        logger.info("Sorting results by: {}", metric);

        if(metric.equalsIgnoreCase("Reviews")){
            By sort = By.id("sortByBtn");
            WebElement sortBtn = driver.findElement(sort);

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", sortBtn);
            js.executeScript("arguments[0].click();", sortBtn);

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", reviews);
            wait.until(ExpectedConditions.visibilityOf(reviews));
            js.executeScript("arguments[0].click();", reviews);

            Thread.sleep(1500);
            logger.info("Applied 'Reviews' sort successfully.");
        } else {
            By sort = By.id("sort-btn");
            WebElement sortBtn = wait.until(ExpectedConditions.elementToBeClickable(sort));

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", sortBtn);
            sortBtn.click();

            WebElement sortByScore = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@id='sort1']")));
            js.executeScript("arguments[0].click()", sortByScore);

            By enBtnPath = By.xpath("(//div[@class='button primary medium'])[1]");
            WebElement enBtn = wait.until(ExpectedConditions.presenceOfElementLocated(enBtnPath));
            js.executeScript("arguments[0].click()", enBtn);

            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//ul[@class='sk-flex']")));
            Thread.sleep(1500);
            logger.info("Applied 'Sulekha Score' sort successfully.");
        }
    }


    public boolean print_results(double minRating, int minReviews){
        logger.info("Capturing results with rating > {} and reviews > {}", minRating, minReviews);

        wait.until(ExpectedConditions.presenceOfElementLocated(ser));
        List<WebElement> services = driver.findElements(ser);

        List<String> names = new ArrayList<>();
        List<String> adds = new ArrayList<>();

        for(WebElement service : services){
            String name = service.findElement(By.tagName("h3")).getText();
            String address = service.findElement(By.tagName("address")).getText();

            String ratingStr = service.findElement(By.xpath(".//span[@class='font-bold h-5 leading-5 text-gray-800 text-lg']")).getText();
            double rating = Double.parseDouble(ratingStr);

            String reviewsText = service.findElement(By.xpath(".//a[contains(text(), 'Reviews')]")).getText();
            String digits = reviewsText.replaceAll("[^0-9]", "");
            int reviewCount = digits.isEmpty() ? 0 : Integer.parseInt(digits);

            if(rating > minRating && reviewCount > minReviews){
                if(names.size() < 5){
                    names.add(name);
                    adds.add(address);
                }
            }
        }

        for(int i=0; i<names.size(); i++){
            logger.info("Result {} → Name: {}, Address: {}", i + 1, names.get(i), adds.get(i));

            System.out.print("Name: " + names.get(i) + ", ");
            System.out.println("Address: " + adds.get(i));
        }

        driver.navigate().to(ConfigReader.get("base.url"));

        logger.info("Navigated back to base url");

        return names.size() == 5 && adds.size() == 5;
    }
}