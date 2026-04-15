package tests;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DrivePage;
import pages.LoginPage;
import utils.ExtentReportManager;

import java.io.File;
import java.time.Duration;

public class DriveTest extends BaseTest {

    private DrivePage drivePage;
    private LoginPage loginPage;

    private static final String BASE_URL = "https://app.nubo.email";
    private static final String VALID_USERNAME = "autotest@nubo.email";
    private static final String VALID_PASSWORD = "Welcome@123";

    @BeforeMethod
    public void loginAndNavigate() {
        driver.get(BASE_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Wait for login page
        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));

        // Login
        loginPage = new LoginPage(driver);
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        // Wait for inbox to load
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        wait.until(ExpectedConditions.titleContains("Inbox"));

        drivePage = new DrivePage(driver);
    }

    // ==================== Test Cases ====================

    /**
     * TC-13: Drive File Upload
     * Priority : P1 – High
     * Type : Functional / Positive
     *
     * Preconditions : User is logged in.
     * Steps:
     * 1. Navigate to Drive from the left sidebar.
     * 2. Verify the Drive page is displayed.
     * 3. Click the top-right "Upload Files" button and send a file via sendKeys.
     * 4. Verify the uploaded file appears in the Drive file list.
     *
     * Expected Result:
     * - Drive page loads with "My Drive" visible.
     * - File is uploaded successfully.
     * - The file name appears in the Drive file list.
     */
    @Test(priority = 1, description = "TC-13: Drive File Upload — upload via top-right button and verify file appears")
    public void testDriveFileUpload() {
        test = ExtentReportManager.createTest(
                "TC-13: Drive File Upload",
                "Verify that a file can be uploaded to Drive using the Upload Files button " +
                        "and the file appears in the Drive file list");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Step 1: Navigate to Drive ─────────────────────────────────────────
        drivePage.navigateToDrive();
        test.log(Status.INFO, "Step 1: Navigated to Drive via left sidebar");
        takeScreenshot("TC_13_DrivePageLoaded");

        // ── Step 2: Verify Drive page is displayed ────────────────────────────
        Assert.assertTrue(drivePage.isDrivePageDisplayed(),
                "Drive page should be displayed with 'My Drive' visible");
        test.log(Status.PASS, "Step 2: Drive page is displayed — 'My Drive' heading visible");

        // ── Step 3: Upload a file ─────────────────────────────────────────────
        // Use the .xlsx test file from test-data directory
        String testFileName = "Design Form_Legal Tech.xlsx";
        String filePath = new File("test-data/" + testFileName).getAbsolutePath();

        // Verify the test file exists
        Assert.assertTrue(new File(filePath).exists(),
                "Test file should exist at: " + filePath);
        test.log(Status.INFO, "Step 3: Uploading file: " + testFileName + " (path: " + filePath + ")");

        drivePage.uploadFileViaTopButton(filePath);
        test.log(Status.INFO, "Step 3: Triggered upload via hidden file input using sendKeys");

        takeScreenshot("TC_13_AfterUploadTriggered");

        // Wait for upload to complete
        drivePage.waitForUploadComplete();
        test.log(Status.INFO, "Step 3: Upload processing complete");

        takeScreenshot("TC_13_AfterUploadComplete");

        // ── Step 4: Verify file appears in Drive ──────────────────────────────
        boolean fileVisible = drivePage.isFileVisibleInDrive(testFileName);
        takeScreenshot("TC_13_FileInDriveList");

        Assert.assertTrue(fileVisible,
                "Uploaded file '" + testFileName + "' should appear in the Drive file list");
        test.log(Status.PASS, "Step 4: File '" + testFileName + "' is visible in Drive file list");
    }
}