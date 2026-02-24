package stepDefinitions;

import factory.DriverFactory;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import pages.HomePage;
import io.cucumber.java.en.*;
import utils.ExcelReader;

public class TransportSteps {

    private HomePage homepage;
    private WebDriver driver;
    private String testCaseId;

    public TransportSteps(){
        this.driver = DriverFactory.getDriver();
        this.homepage = new HomePage(driver);
    }

    @Given("I load transport test data {string}")
    public void i_load_transport_test_data(String tc) {

        this.testCaseId = tc;
    }

    @When("I select city from excel")
    public void i_select_city_from_excel() {
        String city = ExcelReader.get(testCaseId, "home.city");
        String loc = homepage.setLocation(city);
        Assert.assertTrue("Unable to set location", loc.contains(city));
    }

    @Then("I search service from excel")
    public void i_search_service_from_excel() throws InterruptedException {
        String service = ExcelReader.get(testCaseId, "home.service");
        String text = homepage.search(service);
        Assert.assertTrue("Unable to select service", text.toLowerCase().contains(service.toLowerCase()));
    }

    @Then("I sort results from excel")
    public void i_sort_results_from_excel() throws InterruptedException {
        String metric = ExcelReader.get(testCaseId, "home.sortMetric");
        homepage.sort(metric);
    }

    @Then("I capture top services from excel thresholds")
    public void i_capture_top_services_from_excel_thresholds() {
        double minRating = ExcelReader.getDouble(testCaseId, "home.minRating");
        int minReviews = ExcelReader.getInt(testCaseId, "home.minReviews");

        boolean result = homepage.print_results(minRating, minReviews);
        Assert.assertTrue("Unable to capture the result", result);
    }
}
