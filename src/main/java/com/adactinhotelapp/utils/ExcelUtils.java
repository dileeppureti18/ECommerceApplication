package com.adactinhotelapp.utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.adactinhotelapp.exceptions.FrameworkException;
import com.aventstack.chaintest.plugins.ChainTestListener;

/**
 * Enhanced ExcelUtils for data-driven testing
 * 
 * Key Improvements:
 * - Cross-platform file path handling
 * - Better exception handling
 * - DataFormatter for all cell types
 * - Support for multiple data formats
 * - Resource management with try-with-resources
 * - Multiple sheet support
 * 
 * @author Framework Team
 * @version 2.0
 */
public class ExcelUtils {
	
	private static final String EXCEL_FILE_PATH = Paths.get(
			System.getProperty("user.dir"), 
			"src", "test", "resources", "testdata", "excels", "MasterTestData.xlsx"
	).toString();
	
	private static DataFormatter formatter = new DataFormatter();
	
	/**
	 * Gets test data from Excel file as HashMap
	 * 
	 * @param testcaseName Name/ID of the test case
	 * @return HashMap containing test data (Column: Value)
	 */
	public static HashMap<String, String> getTestDataFromExcel(String testcaseName) {
		return getTestDataFromExcel(testcaseName, "regression");
	}
	
	/**
	 * Gets test data from Excel file as HashMap with custom sheet name
	 * 
	 * @param testcaseName Name/ID of the test case
	 * @param sheetName Name of the Excel sheet
	 * @return HashMap containing test data (Column: Value)
	 */
	public static HashMap<String, String> getTestDataFromExcel(String testcaseName, String sheetName) {
		
		ChainTestListener.log("Reading test data for: " + testcaseName + " from sheet: " + sheetName);
		
		try (FileInputStream fis = new FileInputStream(EXCEL_FILE_PATH);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			
			if (ws == null) {
				String errorMsg = "Sheet not found: " + sheetName;
				ChainTestListener.log(errorMsg);
				throw new FrameworkException(errorMsg);
			}
			
			ArrayList<Row> testCaseRows = getTestCaseRows(ws, testcaseName);
			
			if (testCaseRows.isEmpty()) {
				String errorMsg = "Test case not found in Excel: " + testcaseName;
				ChainTestListener.log(errorMsg);
				throw new FrameworkException(errorMsg);
			}
			
			HashMap<String, String> testDataMap = new HashMap<>();
			
			// First row contains column headers
			Row headerRow = testCaseRows.get(0);
			// Second row contains test data
			Row dataRow = testCaseRows.get(1);
			
			for (int i = 1; i < headerRow.getLastCellNum(); i++) {
				String columnName = getCellValueAsString(headerRow.getCell(i));
				String cellValue = getCellValueAsString(dataRow.getCell(i));
				
				testDataMap.put(columnName, cellValue);
			}
			
			ChainTestListener.log("Test data loaded successfully for: " + testcaseName);
			return testDataMap;
			
		} catch (FileNotFoundException e) {
			String errorMsg = "Excel file not found: " + EXCEL_FILE_PATH;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		} catch (IOException e) {
			String errorMsg = "Error reading Excel file: " + e.getMessage();
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Gets test data from custom Excel file path
	 * 
	 * @param filePath Path to Excel file
	 * @param sheetName Name of the Excel sheet
	 * @param testcaseName Name/ID of the test case
	 * @return HashMap containing test data
	 */
	public static HashMap<String, String> getTestDataFromExcel(String filePath, String sheetName, String testcaseName) {
		
		ChainTestListener.log("Reading test data from: " + filePath);
		
		try (FileInputStream fis = new FileInputStream(filePath);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			
			if (ws == null) {
				throw new FrameworkException("Sheet not found: " + sheetName);
			}
			
			ArrayList<Row> testCaseRows = getTestCaseRows(ws, testcaseName);
			
			if (testCaseRows.isEmpty()) {
				throw new FrameworkException("Test case not found: " + testcaseName);
			}
			
			HashMap<String, String> testDataMap = new HashMap<>();
			
			Row headerRow = testCaseRows.get(0);
			Row dataRow = testCaseRows.get(1);
			
			for (int i = 1; i < headerRow.getLastCellNum(); i++) {
				String columnName = getCellValueAsString(headerRow.getCell(i));
				String cellValue = getCellValueAsString(dataRow.getCell(i));
				testDataMap.put(columnName, cellValue);
			}
			
			return testDataMap;
			
		} catch (FileNotFoundException e) {
			throw new FrameworkException("Excel file not found: " + filePath, e);
		} catch (IOException e) {
			throw new FrameworkException("Error reading Excel file: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Gets multiple test data sets for data-driven testing
	 * 
	 * @param testcaseName Name/ID of the test case
	 * @param sheetName Name of the Excel sheet
	 * @return List of HashMaps containing test data
	 */
	public static List<HashMap<String, String>> getAllTestDataSets(String testcaseName, String sheetName) {
		
		ChainTestListener.log("Reading all test data sets for: " + testcaseName);
		List<HashMap<String, String>> testDataList = new ArrayList<>();
		
		try (FileInputStream fis = new FileInputStream(EXCEL_FILE_PATH);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			
			if (ws == null) {
				throw new FrameworkException("Sheet not found: " + sheetName);
			}
			
			ArrayList<Row> testCaseRows = getTestCaseRows(ws, testcaseName);
			
			if (testCaseRows.size() < 2) {
				throw new FrameworkException("Insufficient test data for: " + testcaseName);
			}
			
			Row headerRow = testCaseRows.get(0);
			
			// Process all data rows (skip header)
			for (int rowIndex = 1; rowIndex < testCaseRows.size(); rowIndex++) {
				HashMap<String, String> testDataMap = new HashMap<>();
				Row dataRow = testCaseRows.get(rowIndex);
				
				for (int i = 1; i < headerRow.getLastCellNum(); i++) {
					String columnName = getCellValueAsString(headerRow.getCell(i));
					String cellValue = getCellValueAsString(dataRow.getCell(i));
					testDataMap.put(columnName, cellValue);
				}
				
				testDataList.add(testDataMap);
			}
			
			ChainTestListener.log("Loaded " + testDataList.size() + " test data sets");
			return testDataList;
			
		} catch (FileNotFoundException e) {
			throw new FrameworkException("Excel file not found: " + EXCEL_FILE_PATH, e);
		} catch (IOException e) {
			throw new FrameworkException("Error reading Excel file: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Gets all rows for a specific test case
	 * 
	 * @param ws XSSFSheet object
	 * @param testcaseName Name/ID of the test case
	 * @return ArrayList of Rows matching the test case
	 */
	private static ArrayList<Row> getTestCaseRows(XSSFSheet ws, String testcaseName) {
		
		ArrayList<Row> allRows = new ArrayList<>();
		
		// Get all non-null rows
		for (int i = 0; i <= ws.getLastRowNum(); i++) {
			if (ws.getRow(i) != null) {
				allRows.add(ws.getRow(i));
			}
		}
		
		ArrayList<Row> testCaseRows = new ArrayList<>();
		
		// Find rows matching test case name
		for (Row row : allRows) {
			Cell firstCell = row.getCell(0);
			if (firstCell != null) {
				String cellValue = getCellValueAsString(firstCell);
				if (cellValue.equalsIgnoreCase(testcaseName)) {
					testCaseRows.add(row);
				}
			}
		}
		
		return testCaseRows;
	}
	
	/**
	 * Converts cell value to String regardless of cell type
	 * Handles: String, Numeric, Boolean, Formula, Blank
	 * 
	 * @param cell Cell object
	 * @return String representation of cell value
	 */
	private static String getCellValueAsString(Cell cell) {
		if (cell == null) {
			return "";
		}
		return formatter.formatCellValue(cell);
	}
	
	/**
	 * Gets all data from a specific sheet as 2D array
	 * Useful for TestNG DataProvider
	 * 
	 * @param sheetName Name of the Excel sheet
	 * @return 2D Object array
	 */
	public static Object[][] getSheetData(String sheetName) {
		
		ChainTestListener.log("Reading all data from sheet: " + sheetName);
		
		try (FileInputStream fis = new FileInputStream(EXCEL_FILE_PATH);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			
			if (ws == null) {
				throw new FrameworkException("Sheet not found: " + sheetName);
			}
			
			int totalRows = ws.getLastRowNum();
			int totalCols = ws.getRow(0).getLastCellNum();
			
			Object[][] data = new Object[totalRows][totalCols];
			
			for (int i = 1; i <= totalRows; i++) { // Skip header row
				Row row = ws.getRow(i);
				for (int j = 0; j < totalCols; j++) {
					data[i-1][j] = getCellValueAsString(row.getCell(j));
				}
			}
			
			ChainTestListener.log("Loaded data: " + totalRows + " rows x " + totalCols + " columns");
			return data;
			
		} catch (FileNotFoundException e) {
			throw new FrameworkException("Excel file not found: " + EXCEL_FILE_PATH, e);
		} catch (IOException e) {
			throw new FrameworkException("Error reading Excel file: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Gets the count of test cases in a sheet
	 * 
	 * @param sheetName Name of the Excel sheet
	 * @return Number of rows (excluding header)
	 */
	public static int getRowCount(String sheetName) {
		try (FileInputStream fis = new FileInputStream(EXCEL_FILE_PATH);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			if (ws == null) {
				return 0;
			}
			return ws.getLastRowNum();
			
		} catch (IOException e) {
			throw new FrameworkException("Error reading Excel file: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Gets the column count for a sheet
	 * 
	 * @param sheetName Name of the Excel sheet
	 * @return Number of columns
	 */
	public static int getColumnCount(String sheetName) {
		try (FileInputStream fis = new FileInputStream(EXCEL_FILE_PATH);
			 XSSFWorkbook wb = new XSSFWorkbook(fis)) {
			
			XSSFSheet ws = wb.getSheet(sheetName);
			if (ws == null || ws.getRow(0) == null) {
				return 0;
			}
			return ws.getRow(0).getLastCellNum();
			
		} catch (IOException e) {
			throw new FrameworkException("Error reading Excel file: " + e.getMessage(), e);
		}
	}
}
