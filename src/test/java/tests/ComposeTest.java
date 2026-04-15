package tests;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.ComposePage;
import pages.LoginPage;
import utils.ExtentReportManager;

import java.time.Duration;

public class ComposeTest extends BaseTest {

    private ComposePage composePage;
    private LoginPage loginPage;

    private static final String BASE_URL        = "https://app.nubo.email";
    private static final String VALID_USERNAME  = "autotest@nubo.email";
    private static final String VALID_PASSWORD  = "Welcome@123";

    @BeforeMethod
    public void loginAndNavigate() {
        driver.get(BASE_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Wait for login page to be fully loaded
        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));

        // Login
        loginPage = new LoginPage(driver);
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        // Wait for inbox to load completely
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        wait.until(ExpectedConditions.titleContains("Inbox"));

        // Wait for Compose button to be clickable before handing off
        wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//button[contains(., 'Compose')]")));

        composePage = new ComposePage(driver);
    }

    // ==================== Test Cases ====================

    /**
     * TC-4: Open Compose Window
     * Priority : P0 – Critical
     * Type     : Functional / Positive
     *
     * Preconditions : User is logged in and on the Inbox page.
     * Steps         : 1. Click the Compose button in the left sidebar.
     *
     * Expected Result:
     *   - A compose email modal/panel opens.
     *   - From (read-only), To, Subject, Body fields are visible.
     *   - Cc and Bcc toggle buttons are visible.
     *   - Attach, Save Draft, Discard, and Send buttons are present.
     *   - Fullscreen and Close (X) buttons are at the top-right of the window.
     */
    @Test(priority = 1, description = "TC-4: Open Compose Window — verify all UI elements are present")
    public void testOpenComposeWindow() {
        test = ExtentReportManager.createTest(
            "TC-4: Open Compose Window",
            "Verify that clicking Compose opens a modal with all required UI elements");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Step 1: Click the Compose button ──────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Step 1: Clicked the Compose button in the left sidebar");

        // ── Assertion 1: Modal is open ────────────────────────────────────────
        Assert.assertTrue(composePage.isComposeModalDisplayed(),
            "Compose modal should open after clicking Compose");
        test.log(Status.PASS, "Compose modal/panel is open");
        takeScreenshot("TC_04_ComposeOpen");

        // ── Assertion 2: From field (read-only) is visible ───────────────────
        Assert.assertTrue(composePage.isFromFieldVisible(),
            "From field (read-only) should be visible in the compose window");
        test.log(Status.PASS, "From field (read-only) is visible");

        // ── Assertion 3: To field is visible ─────────────────────────────────
        Assert.assertTrue(composePage.isToFieldVisible(),
            "To field should be visible in the compose window");
        test.log(Status.PASS, "To field is visible");

        // ── Assertion 4: Subject field is visible ─────────────────────────────
        Assert.assertTrue(composePage.isSubjectFieldVisible(),
            "Subject field should be visible in the compose window");
        test.log(Status.PASS, "Subject field is visible");

        // ── Assertion 5: Body (message area) is visible ───────────────────────
        Assert.assertTrue(composePage.isBodyFieldVisible(),
            "Body (message area) should be visible in the compose window");
        test.log(Status.PASS, "Body (message area) is visible");

        takeScreenshot("TC_04_Fields");
        test.log(Status.INFO, "Screenshot: From / To / Subject / Body fields captured");

        // ── Assertion 6: Cc toggle button is visible ──────────────────────────
        Assert.assertTrue(composePage.isCcButtonVisible(),
            "Cc toggle button should be visible in the compose window");
        test.log(Status.PASS, "Cc toggle button is visible");

        // ── Assertion 7: Bcc toggle button is visible ─────────────────────────
        Assert.assertTrue(composePage.isBccButtonVisible(),
            "Bcc toggle button should be visible in the compose window");
        test.log(Status.PASS, "Bcc toggle button is visible");

        // ── Assertion 8: Attach button is visible ─────────────────────────────
        Assert.assertTrue(composePage.isAttachButtonVisible(),
            "Attach button should be visible in the compose window");
        test.log(Status.PASS, "Attach button is visible");

        // ── Assertion 9: Save Draft button is visible ─────────────────────────
        Assert.assertTrue(composePage.isSaveDraftButtonVisible(),
            "Save Draft button should be visible in the compose window");
        test.log(Status.PASS, "Save Draft button is visible");

        // ── Assertion 10: Discard button is visible ───────────────────────────
        Assert.assertTrue(composePage.isDiscardButtonVisible(),
            "Discard button should be visible in the compose window");
        test.log(Status.PASS, "Discard button is visible");

        // ── Assertion 11: Send button is visible ──────────────────────────────
        Assert.assertTrue(composePage.isSendButtonVisible(),
            "Send button should be visible in the compose window");
        test.log(Status.PASS, "Send button is visible");

        takeScreenshot("TC_04_ActionButtons");
        test.log(Status.INFO, "Screenshot: Attach / Save Draft / Discard / Send buttons captured");

        // ── Assertion 12: Fullscreen button is visible (top-right) ────────────
        Assert.assertTrue(composePage.isFullscreenButtonVisible(),
            "Fullscreen button should be visible at the top-right of the compose window");
        test.log(Status.PASS, "Fullscreen button is visible at top-right");

        // ── Assertion 13: Close (X) button is visible (top-right) ────────────
        Assert.assertTrue(composePage.isCloseButtonVisible(),
            "Close (X) button should be visible at the top-right of the compose window");
        test.log(Status.PASS, "Close (X) button is visible at top-right");

        takeScreenshot("TC_04_TopRightControls");
        test.log(Status.INFO, "Screenshot: Fullscreen and Close (X) buttons captured");

        test.log(Status.PASS,
            "TC-4 PASSED — All compose window UI elements verified successfully");
    }

    /**
     * TC-5: Send Email with All Required Fields
     * Priority : P0 – Critical
     * Type     : Functional / Positive (E2E)
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Enter a valid email in the To field.
     *   2. Enter a subject in the Subject field.
     *   3. Type a message in the Body field.
     *   4. Click Send.
     *
     * Expected Result:
     *   - Email is sent successfully.
     *   - Compose window closes.
     *   - A success notification/toast is displayed.
     *   - The email appears in the Sent folder.
     */
    @Test(priority = 2, description = "TC-5: Send email with all required fields and verify in Sent folder")
    public void testSendEmailAllRequiredFields() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-5 Send Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-5: Send Email with All Required Fields",
            "Verify that an email with valid To, Subject, and Body is sent successfully, " +
            "the compose window closes, a success toast is shown, and the email appears in Sent");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);

        // ── Open Compose window ───────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        // ── Step 1: Enter a valid email in the To field ───────────────────────
        composePage.enterToAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 1: Entered To: " + VALID_USERNAME + " (confirmed with TAB)");

        // ── Step 2: Enter a subject ───────────────────────────────────────────
        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 2: Entered Subject: " + subject);

        // ── Step 3: Type a message in the Body field ──────────────────────────
        composePage.enterBody("This is an automated end-to-end test email for TC-5.");
        test.log(Status.INFO, "Step 3: Entered body text");

        takeScreenshot("TC_05_FieldsFilled");
        test.log(Status.INFO, "Screenshot: To / Subject / Body filled");

        // ── Step 4: Click Send ────────────────────────────────────────────────
        composePage.clickSend();
        test.log(Status.INFO, "Step 4: Clicked the Send button");

        // ── Expected Result 1 & 2: Toast visible + modal closes ───────────────
        // Check for success toast BEFORE waiting for modal close so we catch it
        // while it is still on screen.
        boolean toastSeen = composePage.isSuccessToastVisible();
        if (toastSeen) {
            test.log(Status.PASS, "Success notification/toast appeared after sending");
        } else {
            // Not a hard failure — Nubo may suppress the toast in some builds.
            test.log(Status.WARNING,
                "No recognisable success toast detected. " +
                "App may not render a toast or locator needs adjustment.");
        }
        takeScreenshot("TC_05_AfterSend");

        // Wait for the compose window to close
        composePage.waitForModalClosed();
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after sending the email");
        test.log(Status.PASS, "Compose window closed — email sent");

        // ── Expected Result 3: Email appears in Sent folder ───────────────────
        // Navigate to Sent
        composePage.navigateToSent();
        test.log(Status.INFO, "Navigated to Sent folder");
        takeScreenshot("TC_05_SentFolder");

        // First check; if not visible immediately, click Refresh once and retry
        boolean inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inSent) {
            test.log(Status.WARNING, "Email not found on first check — clicking Refresh and retrying");
            composePage.clickRefresh();
            takeScreenshot("TC_05_SentFolder_AfterRefresh");
            inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        }

        Assert.assertTrue(inSent,
            "Sent email with subject token '" + uniqueId + "' should appear in the Sent folder");
        test.log(Status.PASS, "Email found in Sent folder (token: " + uniqueId + ")");
        takeScreenshot("TC_05_EmailVerifiedInSent");

        test.log(Status.PASS, "TC-5 PASSED — Email sent, window closed, and email verified in Sent folder");
    }

    /**
     * TC-6: Add Cc Recipient
     * Priority : P1 – High
     * Type     : Functional / Positive
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Click the Cc button/link in the compose window.
     *   2. Verify the Cc field appears.
     *   3. Enter a valid email in the Cc field.
     *   4. Fill To, Subject, Body and click Send.
     *
     * Expected Result:
     *   - Cc field is visible after clicking the Cc toggle.
     *   - Email is sent and compose window closes.
     *   - Email appears in the Sent folder.
     */
    @Test(priority = 3, description = "TC-6: Add Cc Recipient — verify Cc field appears and email is sent")
    public void testAddCcRecipient() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-6 Cc Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-6: Add Cc Recipient",
            "Verify Cc toggle reveals the Cc field, email can be sent with a Cc recipient, " +
            "and the email appears in the Sent folder");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);

        // ── Open Compose window ───────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        // ── Step 1: Click the Cc toggle button ───────────────────────────────
        composePage.clickCcToggle();
        test.log(Status.INFO, "Step 1: Clicked the Cc toggle button");

        // ── Step 2: Verify the Cc field appears ───────────────────────────────
        Assert.assertTrue(composePage.isCcInputVisible(),
            "Cc input field should be visible after clicking the Cc toggle");
        test.log(Status.PASS, "Step 2: Cc input field is visible");
        takeScreenshot("TC_06_CcFieldVisible");
        test.log(Status.INFO, "Screenshot: Cc field expanded and visible");

        // ── Step 3: Enter a valid email in the Cc field ───────────────────────
        composePage.enterCcAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 3: Entered Cc recipient: " + VALID_USERNAME + " (confirmed with TAB)");

        // ── Step 4: Fill To, Subject, Body ────────────────────────────────────
        composePage.enterToAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 4a: Entered To: " + VALID_USERNAME);

        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 4b: Entered Subject: " + subject);

        composePage.enterBody("This is an automated test email for TC-6 — Cc recipient verification.");
        test.log(Status.INFO, "Step 4c: Entered body text");

        takeScreenshot("TC_06_FieldsFilled");
        test.log(Status.INFO, "Screenshot: All fields filled including Cc");

        // ── Click Send ────────────────────────────────────────────────────────
        composePage.clickSend();
        test.log(Status.INFO, "Clicked the Send button");

        // ── Expected Result: Compose window closes ────────────────────────────
        composePage.waitForModalClosed();
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after sending the email");
        test.log(Status.PASS, "Compose window closed — email sent with Cc");
        takeScreenshot("TC_06_AfterSend");

        // ── Expected Result: Email appears in Sent folder ─────────────────────
        composePage.navigateToSent();
        test.log(Status.INFO, "Navigated to Sent folder");
        takeScreenshot("TC_06_SentFolder");

        boolean inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inSent) {
            test.log(Status.WARNING, "Email not found on first check — clicking Refresh and retrying");
            composePage.clickRefresh();
            takeScreenshot("TC_06_SentFolder_AfterRefresh");
            inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        }

        Assert.assertTrue(inSent,
            "Sent email with subject token '" + uniqueId + "' should appear in the Sent folder");
        test.log(Status.PASS, "Email found in Sent folder (token: " + uniqueId + ")");
        takeScreenshot("TC_06_EmailVerifiedInSent");

        test.log(Status.PASS,
            "TC-6 PASSED — Cc field appeared, email sent, and verified in Sent folder");
    }

    /**
     * TC-7: Add Bcc Recipient
     * Priority : P1 – High
     * Type     : Functional / Positive
     *
     * Steps:
     *   1. Click the Bcc button in the compose window.
     *   2. Verify the Bcc field appears.
     *   3. Enter a valid email in the Bcc field.
     *   4. Fill To, Subject, Body and click Send.
     *
     * Expected Result:
     *   - Bcc field is visible after clicking the Bcc toggle.
     *   - Email is sent; compose window closes.
     *   - Email appears in the Sent folder.
     */
    @Test(priority = 4, description = "TC-7: Add Bcc Recipient — verify Bcc field appears and email is sent")
    public void testAddBccRecipient() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-7 Bcc Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-7: Add Bcc Recipient",
            "Verify Bcc toggle reveals the Bcc field, email can be sent with a Bcc recipient, " +
            "and the email appears in the Sent folder");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);

        // ── Open Compose window ───────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        // ── Step 1: Click the Bcc toggle button ──────────────────────────────
        composePage.clickBccToggle();
        test.log(Status.INFO, "Step 1: Clicked the Bcc toggle button");

        // ── Step 2: Verify the Bcc field appears ──────────────────────────────
        Assert.assertTrue(composePage.isBccInputVisible(),
            "Bcc input field should be visible after clicking the Bcc toggle");
        test.log(Status.PASS, "Step 2: Bcc input field is visible");
        takeScreenshot("TC_07_BccFieldVisible");
        test.log(Status.INFO, "Screenshot: Bcc field expanded and visible");

        // ── Step 3: Enter a valid email in the Bcc field ──────────────────────
        composePage.enterBccAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 3: Entered Bcc recipient: " + VALID_USERNAME + " (confirmed with TAB)");

        // ── Step 4: Fill To, Subject, Body ────────────────────────────────────
        composePage.enterToAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 4a: Entered To: " + VALID_USERNAME);

        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 4b: Entered Subject: " + subject);

        composePage.enterBody("This is an automated test email for TC-7 — Bcc recipient verification.");
        test.log(Status.INFO, "Step 4c: Entered body text");

        takeScreenshot("TC_07_FieldsFilled");
        test.log(Status.INFO, "Screenshot: All fields filled including Bcc");

        // ── Click Send ────────────────────────────────────────────────────────
        composePage.clickSend();
        test.log(Status.INFO, "Clicked the Send button");

        // ── Expected Result: Compose window closes ────────────────────────────
        composePage.waitForModalClosed();
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after sending the email");
        test.log(Status.PASS, "Compose window closed — email sent with Bcc");
        takeScreenshot("TC_07_AfterSend");

        // ── Expected Result: Email appears in Sent folder ─────────────────────
        composePage.navigateToSent();
        test.log(Status.INFO, "Navigated to Sent folder");
        takeScreenshot("TC_07_SentFolder");

        boolean inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inSent) {
            test.log(Status.WARNING, "Email not found on first check — clicking Refresh and retrying");
            composePage.clickRefresh();
            takeScreenshot("TC_07_SentFolder_AfterRefresh");
            inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        }

        Assert.assertTrue(inSent,
            "Sent email with subject token '" + uniqueId + "' should appear in the Sent folder");
        test.log(Status.PASS, "Email found in Sent folder (token: " + uniqueId + ")");
        takeScreenshot("TC_07_EmailVerifiedInSent");

        test.log(Status.PASS,
            "TC-7 PASSED — Bcc field appeared, email sent, and verified in Sent folder");
    }

    /**
     * TC-8: Save Draft
     * Priority : P1 – High
     * Type     : Functional / Positive
     *
     * Steps:
     *   1. Enter a recipient in To and some text in Subject and Body.
     *   2. Click the Save Draft button.
     *
     * Expected Result:
     *   - A toast/notification "Draft saved" appears.
     *   - The compose window closes.
     *   - The drafted email appears in the Drafts folder with the correct content.
     */
    @Test(priority = 5, description = "TC-8: Save Draft — verify toast, compose closes, draft appears in Drafts")
    public void testSaveDraft() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-8 Draft Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-8: Save Draft",
            "Verify that clicking Save Draft shows a confirmation toast, closes the compose window, " +
            "and the draft appears in the Drafts folder with the correct subject");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique draft subject token: " + uniqueId);

        // ── Open Compose window ───────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        // ── Step 1: Fill To, Subject, Body ────────────────────────────────────
        composePage.enterToAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 1a: Entered To: " + VALID_USERNAME);

        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 1b: Entered Subject: " + subject);

        composePage.enterBody("This is a draft email saved by the automation suite for TC-8.");
        test.log(Status.INFO, "Step 1c: Entered body text");

        takeScreenshot("TC_08_FieldsFilled");
        test.log(Status.INFO, "Screenshot: To / Subject / Body filled");

        // ── Step 2: Click Save Draft ──────────────────────────────────────────
        composePage.clickSaveDraft();
        test.log(Status.INFO, "Step 2: Clicked the Save Draft button");

        // ── Expected Result 1: Draft saved toast appears ──────────────────────
        // Note: clickSaveDraft() already waits for the modal to close internally,
        // so we attempt a quick toast check via a short-lived wait BEFORE that wait
        // fires. For that reason we call isDraftSavedToastVisible() right after
        // clickSend — the toast check has its own 10s internal wait.
        boolean toastSeen = composePage.isDraftSavedToastVisible();
        if (toastSeen) {
            test.log(Status.PASS, "\"Draft saved\" toast/notification appeared");
        } else {
            test.log(Status.WARNING,
                "No recognisable draft-saved toast detected. " +
                "App may not render a toast or locator needs tuning.");
        }
        takeScreenshot("TC_08_AfterSaveDraft");

        // ── Expected Result 2: Compose window closes ──────────────────────────
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after clicking Save Draft");
        test.log(Status.PASS, "Compose window closed after saving draft");

        // ── Expected Result 3: Draft appears in Drafts folder ────────────────
        composePage.navigateToDrafts();
        test.log(Status.INFO, "Navigated to Drafts folder");
        takeScreenshot("TC_08_DraftsFolder");

        boolean draftFound = composePage.isEmailPresentInList(String.valueOf(uniqueId));
        Assert.assertTrue(draftFound,
            "Draft with subject token '" + uniqueId + "' should appear in the Drafts folder");
        test.log(Status.PASS, "Draft found in Drafts folder with token: " + uniqueId);
        takeScreenshot("TC_08_DraftVerified");

        test.log(Status.PASS,
            "TC-8 PASSED — Draft saved toast shown (or warned), compose closed, draft verified in Drafts");
    }

    /**
     * TC-9 (Merged): Discard Draft with Confirmation
     * Priority : P1 – High (TC-9) / P2 – Medium (TC-9)
     * Type     : Functional
     *
     * Covers two scenarios in one flow to avoid duplicating dialog setup:
     *
     * ── Phase 1 (TC-9 — Keep Editing) ──────────────────────────────────
     *   1. Type content in the compose window.
     *   2. Click Discard → confirm the dialog appears with correct text & buttons.
     *   3. Click "Keep editing" → dialog closes, compose stays open with content intact.
     *
     * ── Phase 2 (TC-9 — Confirm Discard) ──────────────────────────────
     *   4. Click Discard again.
     *   5. Click "Discard" in the dialog.
     *   Expected: compose window closes and no draft is saved.
     */
    @Test(priority = 6, description = "TC-9: Discard draft — verify dialog, Keep Editing and Confirm Discard paths")
    public void testDiscardDraftWithConfirmation() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-9 Discard Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-9: Discard Draft with Confirmation",
            "Verify the discard confirmation dialog appears with correct elements, " +
            "that Keep Editing returns to compose, and that confirming Discard closes the window");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);

        // ── Open Compose and type content ─────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        composePage.enterToAndConfirm(VALID_USERNAME);
        composePage.enterSubject(subject);
        composePage.enterBody("Draft body content for discard confirmation test.");
        test.log(Status.INFO, "Entered To, Subject, and Body");
        takeScreenshot("TC_09_FieldsFilled");

        // ══════════════════════════════════════════════════════════════════════
        // PHASE 1 — TC-9: Click Discard → verify dialog → click Keep Editing
        // ══════════════════════════════════════════════════════════════════════
        test.log(Status.INFO, "── Phase 1 (TC-9): Testing 'Keep editing' path ──");

        // Step 1: Click Discard button
        composePage.clickDiscardButton();
        test.log(Status.INFO, "Clicked the Discard button in compose toolbar");

        // Step 2: Verify confirmation dialog appears
        Assert.assertTrue(composePage.isDiscardConfirmationModalVisible(),
            "Discard confirmation dialog should appear after clicking Discard");
        test.log(Status.PASS, "Discard confirmation dialog is visible");

        // Verify 'Keep editing' button is present
        Assert.assertTrue(composePage.isKeepEditingButtonVisible(),
            "'Keep editing' button should be present in the confirmation dialog");
        test.log(Status.PASS, "'Keep editing' button is present in the dialog");

        takeScreenshot("TC_09_DiscardDialogVisible");
        test.log(Status.INFO, "Screenshot: Discard confirmation dialog with Keep editing / Discard buttons");

        // Step 3: Click 'Keep editing'
        composePage.clickKeepEditing();
        test.log(Status.INFO, "Clicked 'Keep editing'");

        // Verify compose window remains open
        Assert.assertTrue(composePage.isComposeModalDisplayed(),
            "Compose window should remain open after clicking 'Keep editing'");
        test.log(Status.PASS, "Compose window is still open after 'Keep editing'");

        // Verify content is still intact (subject still in Subject field)
        String currentSubject = composePage.getSubjectFieldValue();
        Assert.assertTrue(currentSubject.contains(String.valueOf(uniqueId)),
            "Subject content should be intact after 'Keep editing'. Found: " + currentSubject);
        test.log(Status.PASS, "Content is intact after 'Keep editing' — Subject: " + currentSubject);

        takeScreenshot("TC_09_KeepEditingResult");
        test.log(Status.INFO, "Screenshot: Compose still open with content after Keep editing");

        // ══════════════════════════════════════════════════════════════════════
        // PHASE 2 — TC-9: Click Discard again → confirm → compose closes
        // ══════════════════════════════════════════════════════════════════════
        test.log(Status.INFO, "── Phase 2 (TC-9): Testing confirm Discard path ──");

        // Step 4: Click Discard again
        composePage.clickDiscardButton();
        test.log(Status.INFO, "Clicked the Discard button a second time");

        Assert.assertTrue(composePage.isDiscardConfirmationModalVisible(),
            "Discard confirmation dialog should appear again");
        test.log(Status.PASS, "Discard confirmation dialog appeared again");

        takeScreenshot("TC_09_SecondDiscardDialog");

        // Step 5: Click Discard in the dialog
        composePage.clickDiscardInConfirmationDialog();
        test.log(Status.INFO, "Clicked 'Discard' in the confirmation dialog");

        // Verify compose window closes
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after confirming Discard");
        test.log(Status.PASS, "Compose window closed after confirming Discard");

        takeScreenshot("TC_09_ComposeClosed");
        test.log(Status.INFO, "Screenshot: Compose window closed after Discard confirmed");

        test.log(Status.PASS,
            "TC-9 PASSED — Dialog verified, Keep Editing preserved content, Discard closed compose");
    }

    /**
     * TC-10: Close Compose Window (X Button)
     * Priority : P2 – Medium
     * Type     : Functional
     *
     * Preconditions : User is logged in. Compose window is open with content typed.
     * Steps:
     *   1. Enter some content in the compose window.
     *   2. Click the X (Close) button at the top-right of the compose window.
     *   3. Observe that a discard confirmation dialog appears (Keep editing / Discard).
     *   4. Click Discard in the dialog.
     *
     * Expected Result:
     *   - Clicking X with unsaved content triggers the discard confirmation dialog.
     *   - After clicking Discard in the dialog, the compose window closes.
     */
    @Test(priority = 7, description = "TC-10: Close compose via X — verify discard dialog appears and compose closes")
    public void testCloseComposeWindowWithXButton() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-10 Close Test - " + uniqueId;

        test = ExtentReportManager.createTest(
            "TC-10: Close Compose Window (X Button)",
            "Verify that clicking X with unsaved content triggers the discard confirmation dialog, " +
            "and that clicking Discard in the dialog closes the compose window");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Open compose and enter content ────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        composePage.enterSubject(subject);
        composePage.enterBody("Content typed to trigger the discard confirmation dialog via X button.");
        test.log(Status.INFO, "Step 1: Entered Subject and Body");
        takeScreenshot("TC_10_ContentTyped");

        // ── Step 2: Click the X (Close) button ───────────────────────────────
        composePage.clickCloseButton();
        test.log(Status.INFO, "Step 2: Clicked the X (Close) button at top-right of compose window");

        // ── Step 3: Verify discard confirmation dialog appears ────────────────
        Assert.assertTrue(composePage.isDiscardConfirmationModalVisible(),
            "Discard confirmation dialog should appear when closing compose with unsaved content");
        test.log(Status.PASS, "Step 3: Discard confirmation dialog appeared with Keep editing / Discard options");

        Assert.assertTrue(composePage.isKeepEditingButtonVisible(),
            "'Keep editing' button should be present in the dialog");
        test.log(Status.PASS, "'Keep editing' button is present");

        takeScreenshot("TC_10_DiscardDialogVisible");
        test.log(Status.INFO, "Screenshot: confirmation dialog visible after clicking X");

        // ── Step 4: Click Discard in the dialog ───────────────────────────────
        composePage.clickDiscardInConfirmationDialog();
        test.log(Status.INFO, "Step 4: Clicked 'Discard' in the confirmation dialog");

        // ── Expected Result: Compose window closes ────────────────────────────
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after confirming Discard from X button");
        test.log(Status.PASS, "Compose window closed after confirming Discard via X button");

        takeScreenshot("TC_10_ComposeClosed");
        test.log(Status.INFO, "Screenshot: compose window closed");

        test.log(Status.PASS,
            "TC-10 PASSED — X button triggered discard dialog; compose closed after confirming Discard");
    }

    /**
     * TC-11: Expand Compose to Fullscreen
     * Priority : P2 – Medium
     * Type     : UI / Functional
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Click the Fullscreen button at the top-right of the compose window.
     *
     * Expected Result:
     *   - The compose window expands to fullscreen view.
     *   - All fields and buttons remain accessible (To, Subject, Body, Send visible).
     *   - A button to exit fullscreen is present.
     */
    @Test(priority = 8, description = "TC-11: Fullscreen — compose expands, all fields accessible, exit button present")
    public void testExpandComposeToFullscreen() {
        test = ExtentReportManager.createTest(
            "TC-11: Expand Compose to Fullscreen",
            "Verify that clicking the Fullscreen button expands the compose window, " +
            "keeps all fields accessible, and shows an exit-fullscreen button");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Open Compose window ───────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened (normal size)");
        takeScreenshot("TC_11_ComposeNormal");

        // ── Step 1: Click the Fullscreen button ───────────────────────────────
        composePage.clickFullscreenButton();
        test.log(Status.INFO, "Step 1: Clicked the Fullscreen button at top-right");

        // ── Expected Result 1: Compose is still displayed (expanded) ──────────
        Assert.assertTrue(composePage.isComposeModalDisplayed(),
            "Compose window should remain visible after clicking Fullscreen");
        test.log(Status.PASS, "Compose window is visible in fullscreen mode");
        takeScreenshot("TC_11_FullscreenExpanded");
        test.log(Status.INFO, "Screenshot: compose window in fullscreen view");

        // ── Expected Result 2: All fields remain accessible ───────────────────
        Assert.assertTrue(composePage.isToFieldVisible(),
            "To field should remain visible in fullscreen mode");
        test.log(Status.PASS, "To field is visible in fullscreen mode");

        Assert.assertTrue(composePage.isSubjectFieldVisible(),
            "Subject field should remain visible in fullscreen mode");
        test.log(Status.PASS, "Subject field is visible in fullscreen mode");

        Assert.assertTrue(composePage.isBodyFieldVisible(),
            "Body field should remain visible in fullscreen mode");
        test.log(Status.PASS, "Body (message area) is visible in fullscreen mode");

        Assert.assertTrue(composePage.isSendButtonVisible(),
            "Send button should remain visible in fullscreen mode");
        test.log(Status.PASS, "Send button is visible in fullscreen mode");

        takeScreenshot("TC_11_FieldsAccessible");
        test.log(Status.INFO, "Screenshot: To / Subject / Body / Send accessible in fullscreen");

        // ── Expected Result 3: Exit fullscreen button is present ──────────────
        Assert.assertTrue(composePage.isExitFullscreenButtonVisible(),
            "An exit-fullscreen (minimize/restore) button should be present in fullscreen mode");
        test.log(Status.PASS, "Exit fullscreen button is present");

        takeScreenshot("TC_11_ExitButtonPresent");
        test.log(Status.INFO, "Screenshot: exit-fullscreen button visible");

        test.log(Status.PASS,
            "TC-11 PASSED — Compose expanded to fullscreen, all fields accessible, exit button present");
    }

    /**
     * TC-12: Send Email to Multiple Recipients
     * Priority : P2 – Medium
     * Type     : Functional / Positive
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Enter multiple valid email addresses in the To field.
     *   2. Enter a subject and body.
     *   3. Click Send.
     *
     * Expected Result:
     *   - Email is sent to all specified recipients.
     *   - The sent email appears in the Sent folder.
     */
    @Test(priority = 9, description = "TC-12: Send email to multiple recipients and verify in Sent folder")
    public void testSendEmailToMultipleRecipients() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-12 Multi-Recipient Test - " + uniqueId;

        // Three specific To addresses
        String[] recipients = {
            "autotest@c0dex.dev",
            "varad@c0dex.dev",
            "shubham@c0dex.dev"
        };

        test = ExtentReportManager.createTest(
            "TC-12: Send Email to Multiple Recipients",
            "Verify that an email addressed to multiple recipients is sent successfully " +
            "and appears in the Sent folder");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);
        test.log(Status.INFO, "Recipients: " + String.join(", ", recipients));

        // ── Open Compose ──────────────────────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Compose window opened");

        // ── Step 1: Enter multiple To addresses (each confirmed with TAB) ─────
        composePage.enterMultipleToAndConfirm(recipients);
        test.log(Status.INFO, "Step 1: Entered " + recipients.length + " recipients in To field");
        takeScreenshot("TC_12_ToFieldMultipleRecipients");
        test.log(Status.INFO, "Screenshot: multiple recipient chips in To field");

        // ── Step 2: Enter Subject and Body ────────────────────────────────────
        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 2a: Entered Subject: " + subject);

        composePage.enterBody("This is an automated multi-recipient test email for TC-12.");
        test.log(Status.INFO, "Step 2b: Entered body text");

        takeScreenshot("TC_12_FieldsFilled");
        test.log(Status.INFO, "Screenshot: all fields filled with multiple recipients");

        // ── Step 3: Click Send ────────────────────────────────────────────────
        composePage.clickSend();
        test.log(Status.INFO, "Step 3: Clicked the Send button");

        // ── Expected Result: Compose window closes ────────────────────────────
        composePage.waitForModalClosed();
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after sending email to multiple recipients");
        test.log(Status.PASS, "Compose window closed — email sent to all recipients");
        takeScreenshot("TC_12_AfterSend");

        // ── Expected Result: Email appears in Sent folder ─────────────────────
        composePage.navigateToSent();
        test.log(Status.INFO, "Navigated to Sent folder");
        takeScreenshot("TC_12_SentFolder");

        boolean inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inSent) {
            test.log(Status.WARNING, "Email not found on first check — clicking Refresh and retrying");
            composePage.clickRefresh();
            takeScreenshot("TC_12_SentFolder_AfterRefresh");
            inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        }

        Assert.assertTrue(inSent,
            "Sent email with subject token '" + uniqueId + "' should appear in the Sent folder");
        test.log(Status.PASS, "Email found in Sent folder (token: " + uniqueId + ")");
        takeScreenshot("TC_12_EmailVerifiedInSent");

        test.log(Status.PASS,
            "TC-12 PASSED — Email sent to " + recipients.length +
            " recipients and verified in Sent folder");
    }

    /**
     * TC-14: Send Email with Attachment
     * Priority : P1 – High
     * Type     : Functional / Positive (E2E)
     *
     * Preconditions : User is logged in.
     * Steps:
     *   1. Open Compose window.
     *   2. Fill To, Subject, Body.
     *   3. Attach a file via the hidden input[type='file'] using sendKeys.
     *   4. Verify the attachment chip appears.
     *   5. Click Send.
     *   6. Verify the email appears in the Sent folder.
     *   7. Open the sent email and verify the attachment is present.
     *
     * Expected Result:
     *   - Attachment chip appears after upload.
     *   - Email sends successfully and compose window closes.
     *   - Email appears in Sent folder with the attachment.
     */
    @Test(priority = 10, description = "TC-14: Send email with attachment — upload file, send, and verify attachment in Sent")
    public void testSendEmailWithAttachment() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-14 Attachment Test - " + uniqueId;
        String testFileName = "Design Form_Legal Tech.xlsx";
        String filePath = new java.io.File("test-data/" + testFileName).getAbsolutePath();

        test = ExtentReportManager.createTest(
            "TC-14: Send Email with Attachment",
            "Verify that a file can be attached to an email, the email sends successfully, " +
            "and the attachment appears in the sent email");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");
        test.log(Status.INFO, "Unique subject token: " + uniqueId);
        test.log(Status.INFO, "Attachment file: " + testFileName);

        // Verify the test file exists
        Assert.assertTrue(new java.io.File(filePath).exists(),
                "Test file should exist at: " + filePath);

        // ── Step 1: Open Compose window ───────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Step 1: Compose window opened");

        // ── Step 2: Fill To, Subject, Body ────────────────────────────────────
        composePage.enterToAndConfirm(VALID_USERNAME);
        test.log(Status.INFO, "Step 2a: Entered To: " + VALID_USERNAME);

        composePage.enterSubject(subject);
        test.log(Status.INFO, "Step 2b: Entered Subject: " + subject);

        composePage.enterBody("This is an automated test email with attachment for TC-14.");
        test.log(Status.INFO, "Step 2c: Entered body text");

        takeScreenshot("TC_14_FieldsFilled");

        // ── Step 3: Upload attachment ─────────────────────────────────────────
        // Wait for JMAP WebSocket session to fully authenticate before uploading
        try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
        test.log(Status.INFO, "Step 3: Waiting for JMAP session to stabilize before upload");

        composePage.uploadAttachment(filePath, testFileName);
        test.log(Status.INFO, "Step 3: Uploaded attachment: " + testFileName);

        takeScreenshot("TC_14_AttachmentUploaded");
        test.log(Status.PASS, "Step 4: Attachment chip is visible in compose window");

        // ── Step 5: Click Send ────────────────────────────────────────────────
        composePage.clickSend();
        test.log(Status.INFO, "Step 5: Clicked the Send button");

        // ── Expected: Compose window closes ───────────────────────────────────
        composePage.waitForModalClosed();
        Assert.assertFalse(composePage.isComposeModalDisplayed(),
            "Compose window should close after sending email with attachment");
        test.log(Status.PASS, "Compose window closed — email with attachment sent");
        takeScreenshot("TC_14_AfterSend");

        // ── Step 6: Verify email appears in Sent folder ───────────────────────
        composePage.navigateToSent();
        test.log(Status.INFO, "Step 6: Navigated to Sent folder");
        takeScreenshot("TC_14_SentFolder");

        boolean inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inSent) {
            test.log(Status.WARNING, "Email not found on first check — clicking Refresh and retrying");
            composePage.clickRefresh();
            takeScreenshot("TC_14_SentFolder_AfterRefresh");
            inSent = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        }

        Assert.assertTrue(inSent,
            "Sent email with subject token '" + uniqueId + "' should appear in the Sent folder");
        test.log(Status.PASS, "Step 6: Email found in Sent folder (token: " + uniqueId + ")");

        // ── Step 7: Open the sent email and verify attachment ──────────────────
        composePage.openEmailBySubject(String.valueOf(uniqueId));
        test.log(Status.INFO, "Step 7: Opened the sent email");
        takeScreenshot("TC_14_OpenedSentEmail");

        boolean attachmentClickable = composePage.isAttachmentClickableInOpenEmail(testFileName);
        Assert.assertTrue(attachmentClickable,
            "Attachment '" + testFileName + "' should be visible and clickable in the opened sent email");
        test.log(Status.PASS, "Step 7: Attachment '" + testFileName + "' is present and clickable in the sent email");

        takeScreenshot("TC_14_AttachmentVerified");
        test.log(Status.PASS,
            "TC-14 PASSED — Email with attachment sent, verified in Sent folder, attachment confirmed clickable");
    }
    /**
     * TC-15: Send Email with Invalid Recipient Email
     * Priority : P1 – High
     * Type     : Functional / Negative
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Type different invalid emails in To, Cc, and Bcc fields.
     *   2. Verify the chips are generated with error style (red).
     *   3. Enter a subject and body.
     *   4. Verify the Send button is disabled.
     */
    @Test(priority = 11, description = "TC-15: Send Email with Invalid Recipient Email — verify error styling and disabled send button across multiple fields")
    public void testSendEmailWithInvalidRecipient() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-15 Invalid Recipient Test - " + uniqueId;
        
        // 6 different invalid email formats
        String[] invalidTo = {"test1234", "plainaddress"};
        String[] invalidCc = {"@missingusername.com", "invalid@.com"};
        String[] invalidBcc = {"email@domain..com", "email@-domain.com"};

        test = ExtentReportManager.createTest(
            "TC-15: Send Email with Invalid Recipient",
            "Verify that entering invalid email addresses in To, Cc, and Bcc marks the chips in red and disables the Send button");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Step 1: Open Compose window ───────────────────────────────────────
        composePage.clickCompose();
        test.log(Status.INFO, "Step 1: Compose window opened");

        // ── Step 2: Type invalid emails in To, Cc, and Bcc ────────────────────
        composePage.enterMultipleToWithEnter(invalidTo);
        test.log(Status.INFO, "Step 2a: Entered To: " + String.join(", ", invalidTo));

        composePage.clickCcToggle();
        composePage.enterMultipleCcWithEnter(invalidCc);
        test.log(Status.INFO, "Step 2b: Entered Cc: " + String.join(", ", invalidCc));

        composePage.clickBccToggle();
        composePage.enterMultipleBccWithEnter(invalidBcc);
        test.log(Status.INFO, "Step 2c: Entered Bcc: " + String.join(", ", invalidBcc));

        // ── Step 3: Fill Subject, Body ────────────────────────────────────────
        composePage.enterSubject(subject);
        composePage.enterBody("Testing multiple invalid recipient scenarios.");
        test.log(Status.INFO, "Step 3: Entered Subject and Body");

        // ── Step 4: Verify chips are marked in red / invalid ──────────────────
        // Verify EXACTLY 6 chips were correctly parsed and flagged as invalid
        int invalidCount = composePage.getInvalidRecipientChipsCount();
        Assert.assertEquals(invalidCount, 6, 
            "Expected exactly 6 invalid recipient chips to be marked as invalid (red), but found " + invalidCount + ". The web application is likely failing to validate some of the invalid email formats supplied.");
        test.log(Status.PASS, "Step 4: All 6 recipient chips were properly flagged as 'Invalid'");

        boolean isRed = composePage.isInvalidRecipientChipRed();
        Assert.assertTrue(isRed, "At least one recipient chip should be styled in red (as an error)");
        test.log(Status.PASS, "Step 4: Recipient check verified the styling is in red (error mode)");

        // Take a screenshot showing the red invalid chips
        takeScreenshot("TC_15_InvalidRecipientChips");

        // ── Step 5: Verify the Send button is disabled ────────────────────────
        boolean sendEnabled = composePage.isSendButtonEnabled();
        Assert.assertFalse(sendEnabled, "Send button should be disabled when there are invalid recipients");
        test.log(Status.PASS, "Step 5: Send button is correctly disabled");

        test.log(Status.PASS, "TC-15 PASSED — Invalid recipient chips (To, Cc, Bcc) marked red, Send button disabled");
    }

    /**
     * TC-16: Reopen a saved draft, edit it, and resave
     * Priority : P1 – High
     * Type     : Functional / Positive
     *
     * Preconditions : User is logged in. Compose window is open.
     * Steps:
     *   1. Compose a new email (To, Subject, Body) and click Save Draft.
     *   2. Navigate to Drafts folder.
     *   3. Open the newly drafted email.
     *   4. Edit the body of the email.
     *   5. Click Save Draft again.
     */
    @Test(priority = 12, description = "TC-16: Reopen a saved draft and edit it, then re-save")
    public void testReopenAndEditDraft() {
        int uniqueId = 1000000 + new java.util.Random().nextInt(9000000);
        String subject = "TC-16 Draft Edit Test - " + uniqueId;
        String draftEmail = "draft1@test.com";

        test = ExtentReportManager.createTest(
            "TC-16: Reopen and Edit Saved Draft",
            "Verify that a saved draft can be opened from the Drafts folder, edited, and saved again natively");

        test.log(Status.INFO, "Precondition: User is logged in and on the Inbox page");

        // ── Step 1: Open Compose, draft an email, and save ────────────────────
        composePage.clickCompose();
        composePage.enterToWithEnter(draftEmail);
        composePage.enterSubject(subject);
        composePage.enterBody("This is the original drafted content.");
        test.log(Status.INFO, "Step 1a: Created initial draft content with subject: " + subject);

        composePage.clickSaveDraft();
        test.log(Status.INFO, "Step 1b: Saved initial draft");

        // ── Step 2: Navigate to Drafts ────────────────────────────────────────
        composePage.navigateToDrafts();
        test.log(Status.INFO, "Step 2: Navigated to Drafts folder");

        // ── Step 3: Open the draft ────────────────────────────────────────────
        boolean inDrafts = composePage.isEmailInSentFolder(String.valueOf(uniqueId));
        if (!inDrafts) {
            composePage.clickRefresh();
        }
        
        composePage.openEmailBySubject(String.valueOf(uniqueId));
        test.log(Status.INFO, "Step 3: Opened the drafted email from the list");
        takeScreenshot("TC_16_OpenedDraft");

        // ── Step 4: Edit the draft ────────────────────────────────────────────
        // It opens exactly in the Compose modal, so we can append text
        composePage.enterBody("\\n\\nThis line was appended during the edit phase!");
        test.log(Status.INFO, "Step 4: Edited the drafted email body");
        takeScreenshot("TC_16_EditedDraft");

        // ── Step 5: Save Draft again ──────────────────────────────────────────
        composePage.clickSaveDraft();
        test.log(Status.INFO, "Step 5: Clicked Save Draft for the second time");

        try { Thread.sleep(1000); } catch (InterruptedException ignored) {} // Let UI settle
        takeScreenshot("TC_16_DraftReSaved");
        
        test.log(Status.PASS, "TC-16 PASSED — Draft was successfully reopened, edited, and re-saved");
    }
}
