package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ComposePage {

    private WebDriver driver;
    private WebDriverWait wait;
    private WebDriverWait longWait;

    // ==================== Locators ====================

    @FindBy(xpath = "//button[contains(., 'Compose')]")
    private WebElement composeButton;

    @FindBy(css = "input[placeholder*='Recipient email']")
    private WebElement toField;

    @FindBy(css = "input[placeholder='Subject']")
    private WebElement subjectField;

    @FindBy(css = "div[contenteditable='true']")
    private WebElement bodyField;

    @FindBy(xpath = "//button[text()='Send']")
    private WebElement sendButton;

    @FindBy(xpath = "//button[contains(., 'Discard')]")
    private WebElement discardButton;

    @FindBy(xpath = "//button[text()='Cc']")
    private WebElement ccButton;

    @FindBy(xpath = "//button[text()='Bcc']")
    private WebElement bccButton;

    @FindBy(xpath = "//button[contains(., 'Attach')]")
    private WebElement attachButton;

    @FindBy(xpath = "//button[contains(., 'Save Draft')]")
    private WebElement saveDraftButton;

    @FindBy(css = "button[title='Drafts']")
    private WebElement draftsNavButton;

    // ---- TC-C-01 element locators ----

    /** From field — a read-only input or span showing the sender address. */
    @FindBy(xpath = "//label[contains(text(),'From')]/following-sibling::*[1] | //input[@name='from'] | //div[contains(@class,'from')]//input[@readonly] | //span[contains(@class,'from')]")
    private WebElement fromField;

    // ==================== Constructor ====================

    public ComposePage(WebDriver driver) {
        this.driver = driver;
        this.wait     = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ==================== Page Actions ====================

    /**
     * Click the Compose button and wait for the modal to fully appear.
     */
    public void clickCompose() {
        wait.until(ExpectedConditions.elementToBeClickable(composeButton));
        composeButton.click();
        // Wait for the To field to be visible — confirms modal is open
        wait.until(ExpectedConditions.visibilityOf(toField));
        // Also wait for subject field to confirm modal is fully rendered
        wait.until(ExpectedConditions.visibilityOf(subjectField));
    }

    /**
     * Enter recipient email address in the To field.
     * Uses a direct driver.findElement to avoid stale PageFactory proxy.
     */
    public void enterTo(String email) {
        // Use direct By locator to find and click the To field — ensures focus is correct
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("input[placeholder*='Recipient email']")));
        toInput.click();
        toInput.clear();
        toInput.sendKeys(email);
    }

    /**
     * Enter recipient and confirm by pressing Tab (creates a "bubble" tag).
     * NOTE: Keys.ENTER navigates focus to the body div instead of confirming the chip.
     *       Keys.TAB correctly confirms the email tag and moves to the next field.
     */
    public void enterToAndConfirm(String email) {
        // Use direct By locator throughout to avoid stale PageFactory proxy
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("input[placeholder*='Recipient email']")));
        toInput.click();
        toInput.clear();
        toInput.sendKeys(email);
        toInput.sendKeys(Keys.TAB);
        // Wait for the subject field to be focusable — confirms bubble was created and focus moved
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("input[placeholder='Subject']")));
    }

    /**
     * Enter recipient and confirm with Enter key.
     * Use this for invalid email scenarios — Enter key triggers the red "Invalid email" chip
     * with a title attribute (e.g. title="Invalid email: notanemail").
     */
    public void enterToWithEnter(String email) {
        WebElement toInput = null;
        try {
            toInput = driver.findElement(By.cssSelector("input[placeholder*='Recipient email']"));
        } catch (Exception e) {}
        
        if (toInput == null || !toInput.isDisplayed()) {
            toInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[aria-label*='To'], input[name='to']")
            ));
        }

        toInput.click();
        toInput.clear();
        toInput.sendKeys(email);
        toInput.sendKeys(Keys.ENTER);
    }

    /**
     * Enter multiple recipient emails into the To field without re-locating the input.
     */
    public void enterMultipleToWithEnter(String[] emails) {
        WebElement toInput = null;
        try {
            toInput = driver.findElement(By.cssSelector("input[placeholder*='Recipient email']"));
        } catch (Exception e) {}
        
        if (toInput == null || !toInput.isDisplayed()) {
            toInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[aria-label*='To'], input[name='to']")
            ));
        }

        toInput.click();
        for (String email : emails) {
            toInput.sendKeys(email);
            toInput.sendKeys(Keys.ENTER);
            try { Thread.sleep(300); } catch (Exception e) {} // Give UI time to render chip
        }
    }

    /**
     * Enter the email subject.
     */
    public void enterSubject(String subject) {
        wait.until(ExpectedConditions.elementToBeClickable(subjectField));
        subjectField.click();
        subjectField.clear();
        subjectField.sendKeys(subject);
    }

    /**
     * Enter the email body text.
     */
    public void enterBody(String body) {
        wait.until(ExpectedConditions.visibilityOf(bodyField));
        wait.until(ExpectedConditions.elementToBeClickable(bodyField));
        bodyField.click();
        bodyField.sendKeys(body);
    }

    /**
     * Click the Send button using JavaScript to avoid overlay click interception.
     */
    public void clickSend() {
        wait.until(ExpectedConditions.visibilityOf(sendButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", sendButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sendButton);
    }

    /**
     * Check if the Send button is enabled.
     */
    public boolean isSendButtonEnabled() {
        try {
            wait.until(ExpectedConditions.visibilityOf(sendButton));
            return sendButton.isEnabled() && sendButton.getAttribute("disabled") == null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click the "Save Draft" button using JavaScript to avoid overlay interception.
     */
    public void clickSaveDraft() {
        wait.until(ExpectedConditions.visibilityOf(saveDraftButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveDraftButton);
        // Wait for Subject field to disappear — compose closed after draft saved
        // (To-field is already invisible once a chip is created, so it cannot be used here)
        longWait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("input[placeholder='Subject']")));
    }

    /**
     * Navigate to the Drafts section in the left sidebar.
     * Uses text-based XPath and JS click to avoid overlay interception after saving draft.
     */
    public void navigateToDrafts() {
        // Wait for any full-screen overlay (e.g. draft saved confirmation) to disappear
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("div.fixed.inset-0")));
        // Locate Drafts by visible text and JS-click to bypass residual overlay
        WebElement drafts = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(., 'Drafts')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", drafts);
        // Wait for draft list to begin loading by confirming the button is still visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//button[contains(., 'Drafts')]")));
    }

    /**
     * Check if an email with the given subject text appears in the current email list.
     * Works for both Sent and Drafts folders.
     */
    public boolean isEmailPresentInList(String subjectText) {
        try {
            longWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), '" + subjectText + "')]")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click the Discard button using JavaScript to avoid overlay interception.
     */
    public void clickDiscard() {
        wait.until(ExpectedConditions.visibilityOf(discardButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", discardButton);
    }

    /**
     * Compose and send a complete email in one call.
     */
    public void composeAndSend(String to, String subject, String body) {
        clickCompose();
        enterToAndConfirm(to);
        enterSubject(subject);
        enterBody(body);
        clickSend();
    }

    /**
     * Check if the compose modal is currently visible.
     * Uses a direct driver lookup to avoid stale proxy issues.
     */
    public boolean isComposeModalDisplayed() {
        try {
            // Primary: Subject field is always visible in compose regardless of chip state
            List<WebElement> subjects = driver.findElements(
                By.cssSelector("input[placeholder='Subject']"));
            if (!subjects.isEmpty() && subjects.get(0).isDisplayed()) return true;
            // Fallback: To field (visible when no chips have been created yet)
            List<WebElement> toFields = driver.findElements(
                By.cssSelector("input[placeholder*='Recipient email']"));
            return !toFields.isEmpty() && toFields.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * Wait for the compose modal to disappear after sending / saving / discarding.
     */
    public void waitForModalClosed() {
        // Subject field is the most reliable compose-open indicator;
        // wait for it to go invisible rather than the To field (hidden after chip creation)
        longWait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("input[placeholder='Subject']")));
    }

    /**
     * Get the value of the To field.
     */
    public String getToFieldValue() {
        wait.until(ExpectedConditions.visibilityOf(toField));
        return toField.getAttribute("value");
    }

    /**
     * Get the value of the Subject field.
     */
    public String getSubjectFieldValue() {
        wait.until(ExpectedConditions.visibilityOf(subjectField));
        return subjectField.getAttribute("value");
    }

    /**
     * Get the body text.
     */
    public String getBodyText() {
        wait.until(ExpectedConditions.visibilityOf(bodyField));
        return bodyField.getText();
    }

    /**
     * Check if recipient has been "bubbled" (confirmed as a tag/chip).
     */
    public boolean isRecipientBubbled() {
        try {
            List<WebElement> chips = driver.findElements(
                By.cssSelector("span.inline-flex, div.inline-flex"));
            return !chips.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the title attribute of the recipient chip element after confirming.
     * For invalid emails, this will be something like "Invalid email: notanemail".
     */
    public String getRecipientChipTitle() {
        try {
            WebDriverWait chipWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement chip = chipWait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[title*='Invalid email']")));
            return chip.getAttribute("title");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Check if the invalid recipient chip is styled in red (as an error).
     * Assumes the chip has a title indicating invalid email, and checks its classes for red/error indicators.
     */
    public boolean isInvalidRecipientChipRed() {
        try {
            WebDriverWait chipWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement chip = chipWait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[title*='Invalid email']")
            ));
            String classes = chip.getAttribute("class");
            return classes != null && (classes.contains("red") || classes.contains("error") || classes.contains("invalid"));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the total count of recipient chips that are currently marked as invalid on the screen.
     */
    public int getInvalidRecipientChipsCount() {
        try {
            List<WebElement> invalidChips = driver.findElements(By.cssSelector("[title*='Invalid email']"));
            return invalidChips.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Upload a file as an attachment.
     * Clicks the Attach button to activate the file input, then sends the file path.
     *
     * @param absoluteFilePath absolute path to the file
     * @param filename         filename used to verify the chip appeared
     */
    public void uploadAttachment(String absoluteFilePath, String filename) {
        // Step 1: Dismiss the Enable Notifications toast if visible (it blocks the Attach button)
        try {
            WebElement enableBtn = new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[normalize-space(text())='Enable']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", enableBtn);
            Thread.sleep(1000);
        } catch (Exception ignored) {
            // No toast visible
        }

        // Send the file path to the file input
        WebElement fileInput = driver.findElement(By.cssSelector("input[type='file']"));
        fileInput.sendKeys(absoluteFilePath);

        // 1) Wait for the chip with filename to become visible (upload started or finished)
        String nameWithoutExt = filename.contains(".")
            ? filename.substring(0, filename.lastIndexOf('.'))
            : filename;
        String searchName = nameWithoutExt.length() > 10
            ? nameWithoutExt.substring(0, 10)
            : nameWithoutExt;
        
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//*[contains(text(), '" + searchName + "')]")));

        // 2) Wait for the upload to complete by waiting for any loading spinner 
        // / progress bar to disappear, or for the paperclip icon / file size to appear next to the filename.
        try {
            WebDriverWait uploadWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            // Wait for spinner to disappear
            uploadWait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(@class, 'animate-spin') or contains(@class, 'loader') or contains(@class, 'spinner')]")));
            
            // Wait for the paperclip icon (which the user referred to as a "pin") to appear next to the file name
            uploadWait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + searchName + "')]/ancestor::div[contains(@class, 'flex')]//*[contains(@class, 'lucide-paperclip') or contains(@class, 'paperclip') or contains(@class, 'pin')]")));
            Thread.sleep(500); // Tiny buffer for DOM to settle
        } catch (Exception e) {
            System.out.println("Wait for attachment upload completion failed: " + e.getMessage());
        }
    }


    /**
     * Click the Refresh button in the email list header (next to search bar).
     * Used to reload the email list when a sent/drafted email may not yet appear.
     */
    public void clickRefresh() {
        try {
            WebElement refreshBtn = new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@aria-label='Refresh' or @title='Refresh' or contains(@class,'refresh')]"
                )));
            refreshBtn.click();
        } catch (Exception e1) {
            try {
                // Fallback 1: SVG reload icon (short timeout)
                WebElement refreshBtn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button svg.lucide-refresh-cw, button svg.lucide-rotate-cw")));
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].closest('button').click();", refreshBtn);
            } catch (Exception e2) {
                // Fallback 2: browser-level page refresh
                driver.navigate().refresh();
            }
        }
        // Brief wait for the list to reload
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    /**
     * Navigate to the Sent section in the left sidebar using text-based XPath.
     */
    public void navigateToSent() {
        WebElement sent = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.xpath("//button[contains(., 'Sent')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sent);
        // Wait for the Sent list to load
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//button[contains(., 'Sent')]")));
    }

    /**
     * Open an email from the current list by matching text in the subject.
     * Waits for the "Loading..." overlay to disappear before returning.
     *
     * @param subjectText partial or full subject text to match
     */
    public void openEmailBySubject(String subjectText) {
        WebElement email = longWait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//*[contains(text(), '" + subjectText + "')]")));
        email.click();
        // Wait for "Loading..." overlay to disappear — email body not ready until then
        longWait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.xpath("//*[contains(text(), 'Loading...')]")));
    }

    /**
     * Check if an attachment with the given filename is visible in the currently open email.
     *
     * @param filename attachment filename to look for (e.g. "test_attachment.xlsx")
     */
    public boolean isAttachmentPresentInOpenEmail(String filename) {
        try {
            String nameWithoutExt = filename.contains(".")
                ? filename.substring(0, filename.lastIndexOf('.'))
                : filename;
            // Wait for it to be visible
            WebElement attachment = longWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), '" + nameWithoutExt + "')]")));
            return attachment.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if an attachment with the given filename is visible and clickable in the currently open email.
     *
     * @param filename attachment filename to verify
     * @return true if the attachment element is both visible and clickable
     */
    public boolean isAttachmentClickableInOpenEmail(String filename) {
        try {
            String nameWithoutExt = filename.contains(".")
                ? filename.substring(0, filename.lastIndexOf('.'))
                : filename;
            
            // Wait for it to be clickable (visible and enabled)
            // Look for the element that contains the text, or its clickable parent container
            WebElement clickableEl = longWait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(), '" + nameWithoutExt + "')]/ancestor-or-self::*[self::a or self::button or @role='button' or contains(@class, 'flex')][1]")
            ));
            
            // Return true if it responds to state checks positively 
            return clickableEl.isDisplayed() && clickableEl.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== TC-C-01 Verification Helpers ====================

    /**
     * Check if the From field (read-only sender address) is visible inside the compose modal.
     * Nubo renders the From as a disabled/readonly input or a static text element.
     */
    public boolean isFromFieldVisible() {
        try {
            // Strategy 1 — input with a readonly or disabled attribute inside the compose area
            // Scope to elements that also have a value (the sender email)
            List<WebElement> inputs = driver.findElements(
                By.cssSelector("input[readonly][value], input[disabled][value]"));
            for (WebElement el : inputs) {
                String val = el.getAttribute("value");
                if (el.isDisplayed() && val != null && !val.isEmpty()) return true;
            }
            // Strategy 2 — a span/div near a 'From' label that shows the sender address
            List<WebElement> fromLabels = driver.findElements(
                By.xpath("//*[normalize-space(text())='From' or normalize-space(text())='From:']"));
            for (WebElement lbl : fromLabels) {
                if (lbl.isDisplayed()) return true;
            }
            // Strategy 3 — any element with 'from' in its test-id or class within the compose modal
            List<WebElement> fromEls = driver.findElements(
                By.xpath("//*[@data-testid='from' or contains(@class,'from-field') or contains(@class,'sender')]"));
            for (WebElement el : fromEls) {
                if (el.isDisplayed()) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // ── Reusable visibility helper ─────────────────────────────────────────

    /** Returns true if an element matching the locator is visible, false otherwise. */
    private boolean isVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (Exception e) { return false; }
    }

    public boolean isToFieldVisible()         { return isVisible(By.cssSelector("input[placeholder*='Recipient email']")); }
    public boolean isSubjectFieldVisible()    { return isVisible(By.cssSelector("input[placeholder='Subject']")); }
    public boolean isBodyFieldVisible()        { return isVisible(By.cssSelector("div[contenteditable='true']")); }
    public boolean isCcButtonVisible()         { return isVisible(By.xpath("//button[text()='Cc']")); }
    public boolean isBccButtonVisible()        { return isVisible(By.xpath("//button[text()='Bcc']")); }
    public boolean isAttachButtonVisible()     { return isVisible(By.xpath("//button[contains(., 'Attach')]")); }
    public boolean isSaveDraftButtonVisible()  { return isVisible(By.xpath("//button[contains(., 'Save Draft')]")); }
    public boolean isDiscardButtonVisible()    { return isVisible(By.xpath("//button[contains(., 'Discard')]")); }

    public boolean isSendButtonVisible()      { return isVisible(By.xpath("//button[text()='Send']")); }

    /**
     * Check if the Fullscreen button is visible (top-right of compose window).
     * Nubo typically uses title="Fullscreen", an aria-label, or an SVG maximize icon.
     */
    public boolean isFullscreenButtonVisible() {
        try {
            List<WebElement> btns = driver.findElements(
                By.xpath("//button[@title='Fullscreen' or @aria-label='Fullscreen' " +
                         "or @title='fullscreen' or @aria-label='fullscreen' " +
                         "or @title='Expand' or @aria-label='Expand']"));
            for (WebElement b : btns) {
                if (b.isDisplayed()) return true;
            }
            // Also check for SVG maximize / expand icons inside buttons
            List<WebElement> icons = driver.findElements(
                By.cssSelector("button svg.lucide-maximize, button svg.lucide-maximize-2, " +
                               "button svg.lucide-expand"));
            for (WebElement ic : icons) {
                if (ic.isDisplayed()) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if the Close (X) button is visible (top-right of compose window).
     * Nubo renders this as a button with title/aria-label "Close" or an X icon.
     */
    public boolean isCloseButtonVisible() {
        try {
            List<WebElement> btns = driver.findElements(
                By.xpath("//button[@title='Close' or @aria-label='Close' " +
                         "or @title='close' or @aria-label='close']"));
            for (WebElement b : btns) {
                if (b.isDisplayed()) return true;
            }
            // Fallback: SVG X / cross / x-circle icons inside buttons
            List<WebElement> icons = driver.findElements(
                By.cssSelector("button svg.lucide-x, button svg.lucide-x-circle"));
            for (WebElement ic : icons) {
                if (ic.isDisplayed()) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Toast Detection ====================

    /**
     * Generic toast/notification detector.
     * Tries text match → ARIA roles → CSS class names with a 10s timeout.
     *
     * @param expectedTexts one or more substrings to look for (case-insensitive)
     * @return true if any recognisable notification is visible
     */
    private boolean isToastVisible(String... expectedTexts) {
        WebDriverWait toastWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        for (String txt : expectedTexts) {
            try {
                toastWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                             "'abcdefghijklmnopqrstuvwxyz'),'" + txt.toLowerCase() + "')]")));
                return true;
            } catch (Exception ignored) {}
        }
        try {
            List<WebElement> roles = driver.findElements(
                By.cssSelector("[role='status'],[role='alert'],[role='log']"));
            for (WebElement el : roles) {
                if (el.isDisplayed() && !el.getText().isEmpty()) return true;
            }
        } catch (Exception ignored) {}
        try {
            List<WebElement> toasts = driver.findElements(
                By.cssSelector(".toast,.notification,.snackbar,.alert-success,[class*='toast'],[class*='notification']"));
            for (WebElement el : toasts) {
                if (el.isDisplayed()) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public boolean isSuccessToastVisible() {
        return isToastVisible("Message sent", "Email sent", "Sent successfully", "sent");
    }

    public boolean isEmailInSentFolder(String uniqueToken) {
        return isEmailPresentInList(uniqueToken);
    }

    // ==================== Cc / Bcc Field Helpers ====================

    /** Click the Cc toggle button. */
    public void clickCcToggle() {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Cc']"))).click();
    }

    /** Click the Bcc toggle button. */
    public void clickBccToggle() {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Bcc']"))).click();
    }

    /**
     * Check whether the Cc or Bcc input field is visible.
     * @param fieldName "Cc" or "Bcc"
     */
    private boolean isFieldInputVisible(String fieldName) {
        try {
            List<WebElement> inputs = driver.findElements(
                By.cssSelector("input[placeholder*='" + fieldName + "'], " +
                               "input[aria-label*='" + fieldName + "'], " +
                               "input[name='" + fieldName.toLowerCase() + "']"));
            for (WebElement el : inputs) if (el.isDisplayed()) return true;
            List<WebElement> xpathInputs = driver.findElements(
                By.xpath("//label[contains(text(),'" + fieldName + "')]/following-sibling::input | " +
                         "//*[contains(@class,'" + fieldName.toLowerCase() + "')]//input"));
            for (WebElement el : xpathInputs) if (el.isDisplayed()) return true;
            return false;
        } catch (Exception e) { return false; }
    }

    public boolean isCcInputVisible()  { return isFieldInputVisible("Cc"); }
    public boolean isBccInputVisible() { return isFieldInputVisible("Bcc"); }

    /**
     * Enter an email in a Cc or Bcc field and confirm with TAB.
     * @param fieldName "Cc" or "Bcc"
     */
    private void enterFieldAndConfirm(String fieldName, String email) {
        String[] selectors = {
            "input[placeholder*='" + fieldName + "']",
            "input[aria-label*='" + fieldName + "']",
            "input[name='" + fieldName.toLowerCase() + "']",
            "input[placeholder='" + fieldName + "']"
        };
        WebElement input = null;
        for (String sel : selectors) {
            try {
                input = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(sel)));
                break;
            } catch (Exception ignored) {}
        }
        if (input == null) {
            input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(text(),'" + fieldName + "')]/following-sibling::input")));
        }
        input.click();
        input.clear();
        input.sendKeys(email);
        input.sendKeys(Keys.TAB);
    }

    public void enterCcAndConfirm(String email)  { enterFieldAndConfirm("Cc", email); }
    public void enterMultipleCcWithEnter(String[] emails) { enterMultipleFieldsAndConfirm("Cc", emails); }
    public void enterBccAndConfirm(String email) { enterFieldAndConfirm("Bcc", email); }
    public void enterMultipleBccWithEnter(String[] emails) { enterMultipleFieldsAndConfirm("Bcc", emails); }

    private void enterMultipleFieldsAndConfirm(String fieldName, String[] emails) {
        String[] selectors = {
            "input[placeholder*='" + fieldName + "']",
            "input[aria-label*='" + fieldName + "']",
            "input[name='" + fieldName.toLowerCase() + "']",
            "input[placeholder='" + fieldName + "']"
        };
        WebElement input = null;
        for (String sel : selectors) {
            try {
                input = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(sel)));
                break;
            } catch (Exception ignored) {}
        }
        if (input == null) {
            input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(text(),'" + fieldName + "')]/following-sibling::input")));
        }
        input.click();
        for (String email : emails) {
            input.sendKeys(email);
            input.sendKeys(Keys.TAB);
            try { Thread.sleep(300); } catch (Exception e) {}
        }
    }

    public boolean isDraftSavedToastVisible() {
        return isToastVisible("Draft saved", "Saved to Drafts");
    }

    // ==================== TC-C-08 / TC-C-09 Discard Dialog Helpers ====================

    /**
     * Click the Discard button in the compose toolbar.
     * Uses JavaScript click to avoid overlay interception.
     */
    public void clickDiscardButton() {
        WebElement discard = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//button[contains(., 'Discard')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", discard);
    }

    /**
     * Check whether the Discard confirmation modal is visible.
     * Looks for the expected dialog message and both action buttons
     * ("Keep editing" and "Discard").
     *
     * @return true if the confirmation dialog is fully rendered.
     */
    public boolean isDiscardConfirmationModalVisible() {
        try {
            // Nubo does not use role=dialog — detect by the unique "Keep editing" button
            // which only appears inside the discard confirmation dialog.
            WebDriverWait dlgWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            dlgWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(text(),'Keep editing') or contains(text(),'Keep Editing')]"
            )));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if the "Keep editing" button is present inside the confirmation dialog.
     */
    public boolean isKeepEditingButtonVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(text(),'Keep editing') or contains(text(),'Keep Editing')]")))
                .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click the "Keep editing" button in the discard confirmation dialog.
     * Waits for the dialog to disappear before returning.
     */
    public void clickKeepEditing() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//button[contains(text(),'Keep editing') or contains(text(),'Keep Editing')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        // Wait for the Keep editing button to disappear — dialog dismissed
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.xpath("//button[contains(text(),'Keep editing') or contains(text(),'Keep Editing')]")));
        // Wait for Subject field to confirm compose is still open.
        // Subject is always visible in compose regardless of recipient chip state.
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("input[placeholder='Subject']")));
    }

    /**
     * Click the "Discard" button inside the confirmation dialog (not the toolbar button).
     * Targets a button that comes AFTER the "Keep editing" button to avoid re-clicking
     * the toolbar Discard. Waits for the compose modal to close before returning.
     */
    public void clickDiscardInConfirmationDialog() {
        // Wait for the dialog — detected by the Keep editing button (Nubo's dialog marker)
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//button[contains(text(),'Keep editing') or contains(text(),'Keep Editing')]")));
        // Collect ALL visible buttons whose text is exactly "Discard".
        // The LAST one in DOM order is the dialog's Discard action button.
        List<WebElement> discardBtns = driver.findElements(
            By.xpath("//button[normalize-space(text())='Discard']"));
        discardBtns = discardBtns.stream()
            .filter(WebElement::isDisplayed)
            .collect(java.util.stream.Collectors.toList());
        WebElement target = discardBtns.get(discardBtns.size() - 1);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", target);
        // Wait for Subject field to disappear — compose window closed
        longWait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("input[placeholder='Subject']")));
    }

    // ==================== TC-C-10 Close Button Helper ====================

    /**
     * Click the X (Close) button at the top-right of the compose window.
     * Clicking X with unsaved content triggers the same discard confirmation dialog
     * as the Discard toolbar button.
     */
    public void clickCloseButton() {
        // The X button is in a header container 'div.flex.items-center.gap-2'.
        // It is the button immediately AFTER the Fullscreen button (title='Fullscreen').
        // The X button has NO title/aria-label — it's the sibling button after Fullscreen.
        try {
            // Strategy 1: Find the Fullscreen button, then click its next sibling button
            WebElement fullscreenBtn = driver.findElement(
                By.xpath("//button[@title='Fullscreen']"));
            WebElement closeBtn = fullscreenBtn.findElement(
                By.xpath("following-sibling::button"));
            if (closeBtn.isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", closeBtn);
                return;
            }
        } catch (Exception ignored) {}
        // Strategy 2: The last icon-only button inside the compose header gap-2 container
        try {
            List<WebElement> headerBtns = driver.findElements(
                By.cssSelector("div.flex.items-center.gap-2 > button"));
            // Filter to visible, take the last one (X is rightmost)
            for (int i = headerBtns.size() - 1; i >= 0; i--) {
                WebElement b = headerBtns.get(i);
                // Skip the Fullscreen button (has title='Fullscreen')
                if (b.isDisplayed() && !"Fullscreen".equals(b.getAttribute("title"))) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", b);
                    return;
                }
            }
        } catch (Exception ignored) {}
        // Strategy 3: title/aria-label fallback
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@title='Close' or @aria-label='Close']"
            )));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            return;
        } catch (Exception ignored) {}
        throw new RuntimeException("TC-10: Could not locate the Close (X) button in the compose window");
    }

    // ==================== TC-C-11 Fullscreen Helpers ====================

    /**
     * Click the Fullscreen (expand) button at the top-right of the compose window.
     * Tries title/aria-label attributes first, then falls back to SVG icon selectors.
     */
    public void clickFullscreenButton() {
        String[] attrs = {"Fullscreen", "fullscreen", "Expand", "expand", "Maximize", "maximize"};
        for (String attr : attrs) {
            try {
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@title='" + attr + "' or @aria-label='" + attr + "']")));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                return;
            } catch (Exception ignored) {}
        }
        // Fallback: SVG maximize / expand icons
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("button svg.lucide-maximize, button svg.lucide-maximize-2, " +
                           "button svg.lucide-expand")));
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].closest('button').click();", btn);
    }

    /**
     * Check whether the exit-fullscreen (minimize/shrink/restore) button is visible.
     * After expanding, Nubo should swap the maximize icon for a minimize/restore icon.
     */
    public boolean isExitFullscreenButtonVisible() {
        try {
            // Title / aria-label variants
            String[] attrs = {"Exit Fullscreen", "exit fullscreen", "Minimize", "minimize",
                              "Restore", "restore", "Shrink", "shrink", "Compress", "compress"};
            for (String attr : attrs) {
                List<WebElement> btns = driver.findElements(
                    By.xpath("//button[@title='" + attr + "' or @aria-label='" + attr + "']"));
                for (WebElement b : btns) {
                    if (b.isDisplayed()) return true;
                }
            }
            // SVG minimize / shrink icons
            List<WebElement> icons = driver.findElements(
                By.cssSelector("button svg.lucide-minimize, button svg.lucide-minimize-2, " +
                               "button svg.lucide-shrink, button svg.lucide-compress"));
            for (WebElement ic : icons) {
                if (ic.isDisplayed()) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== TC-C-13 Multi-Recipient Helper ====================

    /**
     * Enter multiple email addresses into the To field, confirming each one with TAB
     * to create a recipient chip before moving to the next address.
     *
     * @param emails one or more valid email addresses
     */
    public void enterMultipleToAndConfirm(String... emails) {
        for (int i = 0; i < emails.length; i++) {
            WebElement toInput;
            if (i == 0) {
                // First recipient: the input still has the placeholder 'Recipient email...'
                toInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("input[placeholder*='Recipient email']")));
            } else {
                // After a chip is created, the original input is replaced by a new one:
                //   <input class='flex-1 min-w-[120px] bg-transparent outline-none text-sm' />
                // This input has NO placeholder. Locate it by its CSS class signature.
                toInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("input.flex-1[class*='min-w']")));
            }
            toInput.click();
            toInput.sendKeys(emails[i]);
            toInput.sendKeys(Keys.TAB);
            try { Thread.sleep(800); } catch (InterruptedException ignored) {}
        }
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("input[placeholder='Subject']")));
    }

    /**
     * Get the current page title.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
}
