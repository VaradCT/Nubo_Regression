package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class DrivePage {

    private WebDriver driver;
    private WebDriverWait wait;
    private WebDriverWait longWait;

    // Locators
    private By driveNavButton = By.xpath("//button[@title='Drive'] | //a[@title='Drive'] | " +
            "//button[.//span[text()='Drive']] | //a[.//span[text()='Drive']]");
    private By myDriveHeading = By.xpath("//*[text()='My Drive']");
    private By uploadFilesButton = By.xpath("(//button[contains(., 'Upload Files')])[1]");
    private By fileInput = By.cssSelector("input[type='file']");
    private By folderEmptyMessage = By.xpath("//*[contains(text(), 'This folder is empty')]");

    public DrivePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // ==================== Navigation ====================

    /** Navigate to the Drive section via the left sidebar. */
    public void navigateToDrive() {
        WebElement driveBtn = wait.until(ExpectedConditions.elementToBeClickable(driveNavButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driveBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(myDriveHeading));
    }

    /** Check if we are on the Drive page. */
    public boolean isDrivePageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(myDriveHeading)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Upload ====================

    /**
     * Upload a file using the hidden input[type='file'] element.
     * Uses sendKeys on the file input to bypass the native OS file dialog.
     *
     * @param filePath absolute path to the file to upload
     */
    public void uploadFileViaTopButton(String filePath) {
        // Send the file path directly to the file input
        WebElement input = driver.findElement(fileInput);
        input.sendKeys(filePath);
    }

    /**
     * Wait for upload to complete.
     */
    public void waitForUploadComplete() {
        // Wait for "Uploading" indicator to appear then disappear
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(), 'Uploading')]")));
        } catch (Exception ignored) {
        }

        try {
            longWait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.xpath("//*[contains(text(), 'Uploading')]")));
        } catch (Exception ignored) {
        }

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {
        }
    }

    /**
     * Check if a file appears in the Drive file list.
     * Re-navigates to Drive (since refresh redirects to Inbox) and searches
     * using a short prefix of the file name to handle UI truncation.
     */
    public boolean isFileVisibleInDrive(String fileName) {
        try {
            // Re-navigate to Drive instead of refresh (refresh goes to Inbox)
            navigateToDrive();
            wait.until(ExpectedConditions.visibilityOfElementLocated(myDriveHeading));
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ignored) {
            }

            // If folder is still empty, file isn't there
            List<WebElement> emptyMsgs = driver.findElements(folderEmptyMessage);
            for (WebElement msg : emptyMsgs) {
                if (msg.isDisplayed())
                    return false;
            }

            // Use a short prefix of the name (UI truncates long file names)
            String nameWithoutExt = fileName.contains(".")
                    ? fileName.substring(0, fileName.lastIndexOf('.'))
                    : fileName;
            String searchName = nameWithoutExt.length() > 15
                    ? nameWithoutExt.substring(0, 15)
                    : nameWithoutExt;
            List<WebElement> matches = driver.findElements(
                    By.xpath("//*[contains(text(), '" + searchName + "')]"));
            for (WebElement match : matches) {
                if (match.isDisplayed())
                    return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /** Check if the folder is empty. */
    public boolean isFolderEmpty() {
        try {
            return driver.findElement(folderEmptyMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
