package tests;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.ExtentReportManager;

import java.time.Duration;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    private static final String BASE_URL = "https://app.nubo.email";
    private static final String VALID_USERNAME = "varad@nubo.email";
    private static final String VALID_PASSWORD = "Welcome@123";

    @BeforeMethod
    public void navigateToLogin() {
        driver.get(BASE_URL);

        // Clear all cookies and storage to ensure a fresh session
        driver.manage().deleteAllCookies();
        // Also clear local/session storage to remove any cached auth tokens
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript(
                    "window.localStorage.clear(); window.sessionStorage.clear(); " +
                    "document.cookie.split(';').forEach(function(c) { " +
                    "  document.cookie = c.trim().split('=')[0] + " +
                    "  '=;expires=Thu, 01 Jan 1970 00:00:00 UTC;path=/;'; " +
                    "});");
        } catch (Exception e) {
            System.out.println("[LoginTest] Could not clear storage (page may not be fully loaded): " + e.getMessage());
        }
        // Refresh so the page loads without any residual session data
        driver.navigate().refresh();

        // Wait for login page to fully load (URL + DOM)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.urlContains("/login"));
        // Wait for username field to be rendered — URL changes before React mounts the DOM
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            org.openqa.selenium.By.id("username")));

        loginPage = new LoginPage(driver);
    }

    // ==================== Test Cases ====================

    /**
     * TC-1: Login using valid credentials.
     */
    @Test(priority = 1, description = "TC-1: Login using valid credentials")
    public void testValidLogin() {
        test = ExtentReportManager.createTest("TC-1: Valid Login",
                "Verify successful login with valid credentials");

        test.log(Status.INFO, "Navigated to login page: " + BASE_URL);

        // Step 1: Enter username
        loginPage.enterUsername(VALID_USERNAME);
        test.log(Status.INFO, "Entered username: " + VALID_USERNAME);

        // Step 2: Enter password
        loginPage.enterPassword(VALID_PASSWORD);
        test.log(Status.INFO, "Entered password: ********");

        // Step 3: Click Sign In
        loginPage.clickSignIn();
        test.log(Status.INFO, "Clicked Sign In button");

        // Step 4: Wait for URL to change away from login page
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));

        // Step 5: Assert URL is no longer the login page
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/login"),
                "URL should not contain '/login' after successful login. Actual: " + currentUrl);
        test.log(Status.PASS, "Login successful — redirected to: " + currentUrl);

        // Step 6: Wait for page title to contain Inbox
        wait.until(ExpectedConditions.titleContains("Inbox"));
        String pageTitle = loginPage.getPageTitle();
        Assert.assertTrue(pageTitle.contains("Inbox"),
                "Page title should contain 'Inbox' after login. Actual: " + pageTitle);
        test.log(Status.PASS, "Page title contains 'Inbox': " + pageTitle);

        takeScreenshot("testValidLogin_InboxLoaded");
        test.log(Status.INFO, "Screenshot captured after successful login");
    }

    /**
     * TC-2: Login using invalid credentials.
     */
    @Test(priority = 2, description = "TC-2: Login using invalid credentials")
    public void testInvalidLogin() {
        test = ExtentReportManager.createTest("TC-2: Invalid Login",
                "Verify error message is displayed for invalid credentials");

        test.log(Status.INFO, "Navigated to login page: " + BASE_URL);

        // Step 1: Enter invalid credentials
        loginPage.login("invalid@test.com", "wrongpass");
        test.log(Status.INFO, "Entered invalid credentials: invalid@test.com / wrongpass");

        // Step 2: Assert error message is displayed
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for invalid credentials");
        test.log(Status.PASS, "Error message is displayed");

        // Step 3: Assert error message text
        String errorText = loginPage.getErrorMessage();
        Assert.assertTrue(errorText.contains("Invalid email or password"),
                "Error message should contain 'Invalid email or password'. Actual: " + errorText);
        test.log(Status.PASS, "Error message text: " + errorText);

        // Step 4: Assert URL still contains /login
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/login"),
                "URL should still contain '/login' after failed login. Actual: " + currentUrl);
        test.log(Status.PASS, "URL still contains /login: " + currentUrl);

        takeScreenshot("testInvalidLogin_ErrorMessage");
        test.log(Status.INFO, "Screenshot captured after invalid login attempt");
    }

    /**
     * TC-3: Login using empty fields.
     */
    @Test(priority = 3, description = "TC-3: Login using empty fields")
    public void testEmptyFieldsLogin() {
        test = ExtentReportManager.createTest("TC-3: Empty Fields Login",
                "Verify browser HTML5 validation prevents submission with empty fields");

        test.log(Status.INFO, "Navigated to login page: " + BASE_URL);

        // Step 1: Verify fields have required attribute
        Assert.assertTrue(loginPage.isUsernameFieldRequired(),
                "Username field should have 'required' attribute");
        test.log(Status.PASS, "Username field has 'required' attribute");

        Assert.assertTrue(loginPage.isPasswordFieldRequired(),
                "Password field should have 'required' attribute");
        test.log(Status.PASS, "Password field has 'required' attribute");

        // Step 2: Click Sign In without entering any data
        loginPage.clickSignIn();
        test.log(Status.INFO, "Clicked Sign In with empty fields");

        // Step 3: Assert URL still contains /login
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/login"),
                "URL should still contain '/login' after submitting empty form. Actual: " + currentUrl);
        test.log(Status.PASS, "URL still contains /login — form was not submitted: " + currentUrl);

        // Step 4: Assert we're still on the login page
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(),
                "Username field should still be visible (page did not navigate away)");
        test.log(Status.PASS, "Username field still visible — page did not navigate away");

        takeScreenshot("testEmptyFieldsLogin_Validation");
        test.log(Status.INFO, "Screenshot captured after empty fields validation");
    }
}
