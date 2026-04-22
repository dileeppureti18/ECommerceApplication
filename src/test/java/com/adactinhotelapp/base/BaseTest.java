package com.adactinhotelapp.base;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Parameters;

import com.adactinhotelapp.factory.DriverFactory;
import com.aventstack.chaintest.plugins.ChainTestListener;

/**
 * Enhanced BaseTest class with improved resource management
 * Provides foundation for all test classes
 * 
 * Key Improvements:
 * - Proper driver cleanup (no resource leaks)
 * - Screenshot on test failure
 * - Support for parallel execution
 * - Environment-specific configuration
 * - Better exception handling
 * 
 * @author Framework Team
 * @version 2.0
 */
@Listeners(ChainTestListener.class)
public class BaseTest {

	protected WebDriver driver;
	protected DriverFactory driverFactory;

	/**
	 * Setup method executed before test suite
	 * Initializes configuration properties
	 */
	@BeforeTest
	public void setUp() {
		ChainTestListener.log("========== Test Suite Setup Started ==========");
		driverFactory = new DriverFactory();
		driverFactory.initProp();
		ChainTestListener.log("Configuration initialized successfully");
		ChainTestListener.log("========== Test Suite Setup Completed ==========");
	}

	/**
	 * Setup method with environment parameter
	 * Allows running tests on different environments (QA, UAT, PROD)
	 * 
	 * Usage in TestNG XML:
	 * <parameter name="environment" value="qa"/>
	 * 
	 * @param environment Environment name (qa, uat, prod)
	 */
	@Parameters({"environment"})
	@BeforeTest
	public void setUpWithEnvironment(String environment) {
		ChainTestListener.log("========== Test Suite Setup Started ==========");
		ChainTestListener.log("Target Environment: " + environment);
		driverFactory = new DriverFactory();
		driverFactory.initProp(environment);
		ChainTestListener.log("Configuration initialized for environment: " + environment);
		ChainTestListener.log("========== Test Suite Setup Completed ==========");
	}

	/**
	 * Setup method executed before each test method
	 * Launches browser and application
	 */
	@BeforeMethod
	public void appLaunch() {
		ChainTestListener.log("---------- Test Method Setup Started ----------");
		try {
			driverFactory = new DriverFactory();
			driver = driverFactory.initDriver(DriverFactory.configProp);
			ChainTestListener.log("Browser launched successfully");
			ChainTestListener.log("---------- Test Method Setup Completed ----------");
		} catch (Exception e) {
			ChainTestListener.log("Failed to launch browser: " + e.getMessage());
			throw e;
		}
	}

	/**
	 * Setup method with browser parameter
	 * Allows running tests on different browsers
	 * 
	 * Usage in TestNG XML:
	 * <parameter name="browser" value="chrome"/>
	 * 
	 * @param browser Browser name (chrome, firefox, edge)
	 */
	@Parameters({"browser"})
	@BeforeMethod
	public void appLaunchWithBrowser(String browser) {
		ChainTestListener.log("---------- Test Method Setup Started ----------");
		ChainTestListener.log("Target Browser: " + browser);
		try {
			// Override browser from XML parameter
			DriverFactory.configProp.setProperty("browser", browser);
			
			driverFactory = new DriverFactory();
			driver = driverFactory.initDriver(DriverFactory.configProp);
			ChainTestListener.log("Browser launched successfully: " + browser);
			ChainTestListener.log("---------- Test Method Setup Completed ----------");
		} catch (Exception e) {
			ChainTestListener.log("Failed to launch browser: " + e.getMessage());
			throw e;
		}
	}

	/**
	 * Cleanup method executed after each test method
	 * Captures screenshot on failure and closes browser
	 * 
	 * CRITICAL: Always closes browser to prevent resource leaks
	 * 
	 * @param result ITestResult containing test execution details
	 */
	@AfterMethod
	public void closeBrowser(ITestResult result) {
		ChainTestListener.log("---------- Test Method Cleanup Started ----------");
		
		try {
			// Wait a bit for stability
			Thread.sleep(2000);
			
			// Capture screenshot if test failed
			if (!result.isSuccess()) {
				ChainTestListener.log("Test FAILED: " + result.getName());
				ChainTestListener.log("Capturing screenshot for failed test");
				try {
					ChainTestListener.embed(driverFactory.getScreenshotFile(), "image/png");
					ChainTestListener.log("Screenshot captured successfully");
				} catch (Exception e) {
					ChainTestListener.log("Failed to capture screenshot: " + e.getMessage());
				}
			} else {
				ChainTestListener.log("Test PASSED: " + result.getName());
			}
			
		} catch (InterruptedException e) {
			ChainTestListener.log("Thread interrupted during cleanup: " + e.getMessage());
			Thread.currentThread().interrupt();
		} finally {
			// CRITICAL: Always quit the driver
			if (driver != null) {
				DriverFactory.quitDriver();
				ChainTestListener.log("Browser closed successfully");
			}
		}
		
		ChainTestListener.log("---------- Test Method Cleanup Completed ----------");
	}

	/**
	 * Teardown method executed after test suite
	 */
	@AfterTest
	public void teardown() {
		ChainTestListener.log("========== Test Suite Teardown Started ==========");
		
		try {
			Thread.sleep(1000);
			ChainTestListener.log("All tests in suite completed");
		} catch (InterruptedException e) {
			ChainTestListener.log("Thread interrupted during teardown: " + e.getMessage());
			Thread.currentThread().interrupt();
		}
		
		ChainTestListener.log("========== Test Suite Teardown Completed ==========");
	}
	
	/**
	 * Utility method to get current WebDriver instance
	 * Useful for test classes that need direct driver access
	 * 
	 * @return Current WebDriver instance
	 */
	protected WebDriver getDriver() {
		return driver;
	}
	
	/**
	 * Utility method to take screenshot manually during test
	 * 
	 * @param screenshotName Name for the screenshot
	 */
	protected void takeScreenshot(String screenshotName) {
		try {
			ChainTestListener.log("Taking manual screenshot: " + screenshotName);
			ChainTestListener.embed(driverFactory.getScreenshotFile(screenshotName), "image/png");
		} catch (Exception e) {
			ChainTestListener.log("Failed to take manual screenshot: " + e.getMessage());
		}
	}
}
