package utils;

import java.io.File;

/**
 * Utility class for resolving pre-created test data files used as attachments.
 * Files live under src/test/resources/testdata/ and are committed to the project.
 */
public class TestDataUtil {

    private static final String CSV_FILENAME  = "test_upload_10mb.csv";
    private static final String XLSX_FILENAME = "Design Form_Legal Tech.xlsx";

    /** Returns the absolute path to the pre-stored CSV attachment file. */
    public static String getTestCsvPath() {
        return resolveFile("testdata/" + CSV_FILENAME);
    }

    /** Returns the CSV filename. */
    public static String getCsvFilename() {
        return CSV_FILENAME;
    }

    /** Returns the absolute path to the pre-stored xlsx attachment file. */
    public static String getTestXlsxPath() {
        File file = new File("test-data/" + XLSX_FILENAME);
        if (!file.exists()) {
            throw new IllegalStateException("Test file not found at: " + file.getAbsolutePath());
        }
        return file.getAbsolutePath();
    }

    /** Returns the xlsx filename. */
    public static String getXlsxFilename() {
        return XLSX_FILENAME;
    }

    private static String resolveFile(String relativePath) {
        File file = new File("src/test/resources/" + relativePath);
        if (!file.exists()) {
            throw new IllegalStateException(
                "Test file not found at: " + file.getAbsolutePath() +
                ". Ensure the file exists under src/test/resources/" + relativePath);
        }
        return file.getAbsolutePath();
    }
}
