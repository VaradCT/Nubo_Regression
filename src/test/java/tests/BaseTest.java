package tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.EmailReporter;
import utils.ExtentReportManager;

import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;

public class BaseTest {

    protected WebDriver driver;
    protected ExtentTest test;

    private static final String SCREENSHOTS_DIR = "screenshots";

    // ==================== Suite Lifecycle ====================

    @BeforeSuite
    public void setUpSuite() {
        ExtentReportManager.initReport();
        System.out.println("[Suite] Extent Report initialized.");
    }

    @AfterSuite
    public void tearDownSuite() {
        ExtentReportManager.flushReport();
        System.out.println("[Suite] Extent Report flushed.");

        // Email the report
        String reportPath = ExtentReportManager.getReportPath();
        if (reportPath != null) {
            EmailReporter.sendReport(reportPath);
        }
    }

    // ==================== Test Lifecycle ====================

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        // Suppress Save Password and notification permission popups via prefs
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("credentials_enable_service", false);           // Disable password manager
        prefs.put("profile.password_manager_enabled", false);     // Disable save password prompt
        prefs.put("profile.default_content_setting_values.notifications", 2); // Block notifications
        options.setExperimentalOption("prefs", prefs);

        // Disable automation flags to minimize bot-detection / WAF interference
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        // Enable browser console log capture (for RCA on failures)
        LoggingPreferences logPrefs = new LoggingPreferences();
        logPrefs.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logPrefs);

        driver = new ChromeDriver(options);

        // Page load timeout
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (driver != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                // Capture browser console logs for RCA
                captureBrowserConsoleLogs();
                // Log failure with screenshot
                String screenshotPath = takeScreenshot(result.getMethod().getMethodName() + "_FAIL");
                test.log(Status.FAIL, "Test FAILED: " + result.getThrowable().getMessage());
                if (screenshotPath != null) {
                    attachScreenshotToReport(screenshotPath);
                }
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                String screenshotPath = takeScreenshot(result.getMethod().getMethodName() + "_PASS");
                test.log(Status.PASS, "Test PASSED");
                if (screenshotPath != null) {
                    attachScreenshotToReport(screenshotPath);
                }
            } else if (result.getStatus() == ITestResult.SKIP) {
                test.log(Status.SKIP, "Test SKIPPED: " + result.getThrowable().getMessage());
            }
            driver.quit();
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Takes a screenshot and saves it to the screenshots directory.
     * Returns the absolute path to the saved screenshot, or null on failure.
     */
    protected String takeScreenshot(String fileName) {
        try {
            Path screenshotsPath = Paths.get(SCREENSHOTS_DIR);
            if (!Files.exists(screenshotsPath)) {
                Files.createDirectories(screenshotsPath);
            }

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fullFileName = fileName + "_" + timestamp + ".png";
            Path destination = screenshotsPath.resolve(fullFileName);

            Files.copy(srcFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Screenshot saved: " + destination.toAbsolutePath());
            return destination.toAbsolutePath().toString();
        } catch (IOException e) {
            System.err.println("Failed to take screenshot: " + e.getMessage());
            return null;
        }
    }

    /**
     * Attach a screenshot to the current ExtentTest as a Base64 image.
     */
    private void attachScreenshotToReport(String screenshotPath) {
        try {
            byte[] fileContent = Files.readAllBytes(Paths.get(screenshotPath));
            String base64 = Base64.getEncoder().encodeToString(fileContent);
            test.info("Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
        } catch (IOException e) {
            System.err.println("Failed to attach screenshot to report: " + e.getMessage());
        }
    }

    /**
     * Capture browser JavaScript console logs and log them to the Extent Report.
     * Useful for RCA — surfaces JS errors, warnings, and network failures from the browser.
     */
    private void captureBrowserConsoleLogs() {
        try {
            List<LogEntry> logs = driver.manage().logs().get(LogType.BROWSER).getAll();
            if (logs.isEmpty()) {
                test.log(Status.WARNING, "Browser Console Logs: (none)");
                return;
            }
            StringBuilder sb = new StringBuilder("<b>Browser Console Logs:</b><br><pre>");
            for (LogEntry entry : logs) {
                sb.append("[").append(entry.getLevel()).append("] ")
                  .append(entry.getMessage()).append("<br>");
            }
            sb.append("</pre>");
            test.log(Status.WARNING, sb.toString());
        } catch (Exception e) {
            test.log(Status.WARNING, "Could not retrieve browser console logs: " + e.getMessage());
        }
    }
}
