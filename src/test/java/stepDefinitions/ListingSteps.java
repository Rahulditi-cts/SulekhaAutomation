package stepDefinitions;

import factory.DriverFactory;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import io.cucumber.java.en.*;
import pages.FreeListing;
import utils.ExcelReader;

public class ListingSteps {

    WebDriver driver;
    FreeListing fl;
    private String testCaseId;

    public ListingSteps(){
        this.driver = DriverFactory.getDriver();
        this.fl = new FreeListing(driver);
    }

    @Given("I load listing test data {string}")
    public void i_load_listing_test_data(String tc) {
        this.testCaseId = tc;
    }

    @When("I click on {string}")
    public void i_click_on(String linkText) {
        Assert.assertTrue("Free listing not visible", fl.flisVisible());
        fl.click_on_listing();
    }

    @When("I enter an invalid mobile number")
    public void i_enter_a_invalid_mobile_number() {
        Assert.assertTrue("Input field is not visible", fl.inisVisible());
        String invalid = ExcelReader.get(testCaseId, "listing.invalidMobile");
        fl.give_input_num(invalid);
    }

    @When("I click on send otp")
    public void i_click_on_send_otp() {
        Assert.assertTrue("Otp button is not visible", fl.otpisVisible());
        fl.click_on_otp();
    }

    @Then("I capture the error message")
    public void i_capture_the_error_message() {
        Assert.assertTrue("Error messsage is not visible", fl.msgisVisible());
        String msg = fl.capture_msg();

        String expectedContains = ExcelReader.get(testCaseId, "listing.expectedErrorContains");

//        System.out.println(msg);
//        System.out.println(expectedContains);

        Assert.assertTrue("Unexpected error message: " + msg, msg.contains(expectedContains));
    }
}
