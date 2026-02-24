package hooks;

import factory.DriverFactory;
import io.cucumber.java.*;
import org.openqa.selenium.*;
import utils.Log;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class Hooks {

    private static final Logger logger = Log.get(Hooks.class);
    @Before(order = 1)
    public void launchBrowser() {

        DriverFactory.init_driver();
    }


    @After(order = 1)
    public void takeScreenshot(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        if (!(driver instanceof TakesScreenshot)) {
            logger.warn("Driver does not support screenshots.");
            return;
        }

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            File folder = new File("screenshots");
            if (!folder.exists()) folder.mkdirs();

            String status = scenario.isFailed() ? "FAILED" : "PASSED";
            String cleanName = scenario.getName().replaceAll("[^a-zA-Z0-9]", "_");
            String fileName = cleanName + "_" + status + "_" + System.currentTimeMillis() + ".png";
            File dest = new File(folder, fileName);

            Files.copy(src.toPath(), dest.toPath());


            logger.info("Screenshot saved: {}", dest.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to save screenshot", e);
        }
    }

    @After(order = 0)
    public void quit() {

        DriverFactory.quitDriver();
    }
}
