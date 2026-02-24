package factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import utils.ConfigReader;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public static WebDriver init_driver() {
        if (tlDriver.get() == null) {

            String browser = ConfigReader.get("browser").toLowerCase();

            WebDriver driver;

            switch (browser) {
                case "edge": {
                    String path = System.getProperty("user.dir") + "/drivers/msedgedriver.exe";
                    System.setProperty("webdriver.edge.driver", path);
                    driver = new EdgeDriver();
                    break;
                }
                case "chrome":
                default: {
                    driver = new ChromeDriver();
                    break;
                }
            }

            tlDriver.set(driver);

            driver.manage().window().maximize();
            driver.get(ConfigReader.get("base.url"));
        }

        return tlDriver.get();
    }

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public static void quitDriver() {
        WebDriver driver = tlDriver.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                tlDriver.remove();
            }
        }
    }
}
