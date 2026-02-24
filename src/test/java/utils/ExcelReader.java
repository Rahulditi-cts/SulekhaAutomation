package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class ExcelReader {

    private static final Map<String, Map<String, String>> cache = new HashMap<>();
    private static boolean loaded = false;

    private static void loadOnce() {
        if (loaded) return;

        String resourcePath = ConfigReader.get("testdata.resource");
        String sheetName = ConfigReader.get("testdata.sheet");

        try (InputStream is = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {

            if (is == null) {
                throw new RuntimeException("Excel test data not found at: " + resourcePath
                        + " (place it under src/test/resources/)");
            }

            try (Workbook wb = new XSSFWorkbook(is)) {
                Sheet sheet = wb.getSheet(sheetName);
                if (sheet == null) throw new RuntimeException("Sheet not found: " + sheetName);

                DataFormatter fmt = new DataFormatter();

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row r = sheet.getRow(i);
                    if (r == null) continue;

                    String testCase = fmt.formatCellValue(r.getCell(0)).trim();
                    String key = fmt.formatCellValue(r.getCell(1)).trim();
                    String value = fmt.formatCellValue(r.getCell(2)).trim();

                    if (testCase.isEmpty() || key.isEmpty()) continue;

                    cache.computeIfAbsent(testCase, k -> new HashMap<>()).put(key, value);
                }
            }

            loaded = true;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load Excel test data", e);
        }
    }

    public static String get(String testCaseId, String key) {
        loadOnce();
        Map<String, String> row = cache.get(testCaseId);
        if (row == null) throw new RuntimeException("TestCase not found in Excel: " + testCaseId);
        String val = row.get(key);
        if (val == null) throw new RuntimeException("Key not found for " + testCaseId + ": " + key);
        return val;
    }

    public static int getInt(String testCaseId, String key) {
        return Integer.parseInt(get(testCaseId, key));
    }

    public static double getDouble(String testCaseId, String key) {
        return Double.parseDouble(get(testCaseId, key));
    }
}