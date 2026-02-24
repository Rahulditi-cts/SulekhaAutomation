package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.Log;                                  // <-- added
import org.apache.logging.log4j.Logger;           // <-- added

import java.time.Duration;
import java.util.List;

public class GymPage {
    private static final Logger logger = Log.get(GymPage.class);  // <-- added

    WebDriver driver;
    WebDriverWait wait;
    Actions action;
    JavascriptExecutor js;

    @FindBy(xpath = "//input[@placeholder='Search for a city...']")
    private WebElement locInput;

    @FindBy(xpath = "//input[@placeholder='Find your service']")
    private WebElement searchBar;

    By suggestionBox = By.xpath("//li[contains(., 'Hyderabad')]");
    By ser = By.xpath("//input[@placeholder='Find your service']");
    By sort = By.id("sort-btn");
    By enBtnPath = By.xpath("(//div[@class='button primary medium'])[1]");

    public GymPage(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver, this);
        this.action = new Actions(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.js = (JavascriptExecutor) driver;
        logger.info("GymPage initialized"); // <-- added
    }

    public void sort() throws InterruptedException {

        logger.info("Attempting to sort by 'Sulekha Score'..."); // <-- added
        WebElement sortBtn = wait.until(ExpectedConditions.elementToBeClickable(sort));

        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", sortBtn);

        Thread.sleep(500);
        sortBtn.click();
        logger.info("Clicked sort button (id='sort-btn')"); // <-- added

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement sortByScore = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@id='sort1']")));
        js.executeScript("arguments[0].click()",sortByScore);
        logger.info("Selected 'Sulekha Score' (input#sort1)"); // <-- added

        WebElement enBtn = wait.until(ExpectedConditions.presenceOfElementLocated(enBtnPath));
        js.executeScript("arguments[0].scrollIntoView({block : 'center'});", enBtn);

        wait.until(ExpectedConditions.elementToBeClickable(enBtnPath));

        js.executeScript("arguments[0].click()", enBtn);
        logger.info("Clicked the 'Enquire/Apply' button near sort section"); // <-- added
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//ul[@class='sk-flex']")));

        Thread.sleep(500);
        logger.info("Results container located after sorting"); // <-- added
    }

    public void display_results(){
        By det = By.xpath("//ul[@class='sk-flex']/li");
        List<WebElement> details = driver.findElements(det);
        String rt = details.get(0).findElement(By.tagName("strong")).getText();
        String reu = details.get(1).findElement(By.tagName("strong")).getText();

        logger.info("Response Time: {}, Recently Enquired Users: {}", rt, reu); // <-- added
        System.out.println("Response Time "+ rt+ "\n" + "Recently Enquired Users "+reu);
    }
}