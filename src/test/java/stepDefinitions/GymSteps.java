package stepDefinitions;

import factory.DriverFactory;
import io.cucumber.java.en.*;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import pages.GymPage;
import pages.HomePage;
import utils.ExcelReader;

public class GymSteps {

    private WebDriver driver;
    private GymPage gympage;
    private HomePage homepage;
    private String testCaseId;

    public GymSteps() {
        this.driver = DriverFactory.getDriver();

        if (this.driver == null) {
            this.driver = DriverFactory.init_driver();
        }

        this.gympage = new GymPage(driver);
        this.homepage = new HomePage(driver);
    }

    @Given("I load gym test data {string}")
    public void i_load_gym_test_data(String tc) {
        this.testCaseId = tc;
    }

    @When("I select gym city from excel")
    public void i_select_gym_city_from_excel() {
        String city = ExcelReader.get(testCaseId, "gym.city");
        String loc = homepage.setLocation(city);
        Assert.assertTrue("Unable to set gym city: " + city, loc.contains(city));
    }

    @When("I search gym service from excel")
    public void i_search_gym_service_from_excel() throws InterruptedException {
        String service = ExcelReader.get(testCaseId, "gym.service");
        String typed = homepage.search(service);

        Assert.assertTrue("Unable to search gym service: " + service,
                typed.toLowerCase().contains(service.toLowerCase()));
    }

    @When("I sort gym results from excel")
    public void i_sort_gym_results_from_excel() throws InterruptedException {
        gympage.sort();
    }

    @Then("I capture the response time and num of recently enquired users from the top result")
    public void i_capture_gym_details() {
        gympage.display_results();
    }
}
