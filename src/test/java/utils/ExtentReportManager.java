package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Singleton manager for ExtentReports lifecycle.
 * Call initReport() once before all tests, createTest() per test method,
 * and flushReport() once after all tests complete.
 */
public class ExtentReportManager {

    private static ExtentReports extent;
    private static String reportPath;

    // ThreadLocal so each test method gets its own ExtentTest (parallel-safe)
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() { }

    /**
     * Initialize the ExtentReports instance and Spark reporter.
     * Creates a timestamped HTML file under the reports/ directory.
     */
    public static void initReport() {
        if (extent == null) {
            // Build timestamped report file path
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            reportPath = "reports" + File.separator + "NuboRegression_" + timestamp + ".html";

            // Ensure reports directory exists
            new File("reports").mkdirs();

            // Configure Spark reporter
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setDocumentTitle("Nubo Regression Report");
            spark.config().setReportName("Nubo Email — Regression Suite");
            spark.config().setTheme(Theme.DARK);
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            // Create ExtentReports and attach reporter
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "Nubo Email");
            extent.setSystemInfo("Environment", "Production");
            extent.setSystemInfo("URL", "https://app.nubo.email");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
    }

    /**
     * Create a new test entry in the report.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extent.createTest(testName, description);
        testThreadLocal.set(test);
        return test;
    }

    /**
     * Get the current thread's ExtentTest.
     */
    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    /**
     * Flush the report — writes all logged info to the HTML file.
     */
    public static void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    /**
     * Return the absolute path to the generated report file.
     */
    public static String getReportPath() {
        return reportPath;
    }
}
