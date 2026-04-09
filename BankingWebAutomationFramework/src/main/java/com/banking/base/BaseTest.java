package com.banking.base;

import com.banking.config.ConfigReader;
import com.banking.listeners.TestListener;
import com.banking.utils.LoggerUtils;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestContext;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Listeners(TestListener.class)
public class BaseTest {

    protected WebDriver driver;
    protected LoggerUtils log;

    @BeforeClass(alwaysRun = true)
    @Parameters("browser")
    public void setUp(String browser, ITestContext context) {
        createDirectories();

        log = LoggerUtils.getInstance();
        log.info("Initializing WebDriver for browser: " + browser);

        driver = initializeDriver(browser);

        driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(ConfigReader.getIntProperty("implicit.wait")));
        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(ConfigReader.getIntProperty("page.load.timeout")));
        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();

        context.setAttribute("driver", driver);

        String appUrl = ConfigReader.getProperty("app.url");
        driver.get(appUrl);
        log.info("Application launched: " + appUrl);
    }

    private void createDirectories() {
        ensureDirectory("test-output");
        ensureDirectory("test-output/logs");
        ensureDirectory("test-output/reports");
        ensureDirectory("screenshots");
    }

    private void ensureDirectory(String dirPath) {
        try {
            Path path = Paths.get(dirPath);

            if (Files.exists(path) && !Files.isDirectory(path)) {
                Files.delete(path); // if a file exists with same name, delete it
            }

            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("Created directory: " + dirPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create directory: " + dirPath + " - " + e.getMessage(), e);
        }
    }

    private WebDriver initializeDriver(String browser) {
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--remote-allow-origins=*");
                chromeOptions.addArguments("--start-maximized");
                return new ChromeDriver(chromeOptions);

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                return new FirefoxDriver(firefoxOptions);

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                return new EdgeDriver(edgeOptions);

            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                log.info("Closing WebDriver");
                driver.quit();
            } catch (Exception e) {
                System.out.println("Driver quit failed: " + e.getMessage());
            } finally {
                driver = null;
            }
        }
    }
}