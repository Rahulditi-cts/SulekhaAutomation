package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import utils.ConfigReader;
import utils.Log;
import org.apache.logging.log4j.Logger;

public class FreeListing {

    private static final Logger logger = Log.get(FreeListing.class);

    WebDriver driver;

    @FindBy(xpath = "//a[contains(normalize-space(), 'List Your Business')]")
    WebElement free_listing;

    @FindBy(xpath = "//input[@placeholder = 'Enter 10-digit number']")
    WebElement num_field;

    @FindBy(xpath = "//div[normalize-space()='Send OTP']")
    WebElement send_Otp;

    @FindBy(xpath = "//div[@class='css-146c3p1 r-1tsma7m r-1enofrn r-14gqq1x']")
    WebElement error_msg;

    public FreeListing(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver, this);
        logger.info("FreeListing page initialized.");
    }

    public boolean flisVisible(){
        boolean visible = free_listing.isDisplayed();
        logger.info("'List Your Business' visible: {}", visible);
        return visible;
    }

    public void click_on_listing(){
        logger.info("Clicking 'List Your Business' link");
        free_listing.click();
    }

    public boolean inisVisible(){
        boolean visible = num_field.isDisplayed();
        logger.info("Mobile number input visible: {}", visible);
        return visible;
    }

    public void give_input_num(String number){
        logger.info("Typing mobile number: {}", number);
        num_field.clear();
        num_field.sendKeys(number);
    }

    public boolean otpisVisible(){
        boolean visible = send_Otp.isDisplayed();
        logger.info("'Send OTP' button visible: {}", visible);
        return visible;
    }

    public void click_on_otp(){
        logger.info("Clicking 'Send OTP' button");
        send_Otp.click();
    }

    public boolean msgisVisible(){
        boolean visible = error_msg.isDisplayed();
        logger.info("Error message element visible: {}", visible);
        return visible;
    }

    public String capture_msg(){
        String msg = error_msg.getText();
        logger.info("Captured error message: {}", msg);

        String baseUrl = ConfigReader.get("base.url");
        logger.info("Navigated back to base URL: {}", baseUrl);

        return msg;
    }
}