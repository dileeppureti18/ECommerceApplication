package com.adactinhotelapp.factory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.adactinhotelapp.exceptions.FrameworkException;
import com.aventstack.chaintest.plugins.ChainTestListener;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * Enhanced DriverFactory with WebDriverManager integration and ThreadLocal support
 * for parallel test execution.
 * 
 * Key Improvements:
 * - WebDriverManager for automatic driver management
 * - ThreadLocal for thread-safe parallel execution
 * - Headless mode support
 * - Improved exception handling
 * - Cross-platform file path handling
 * - Browser options configuration
 * 
 * @author Framework Team
 * @version 2.0
 */
public class DriverFactory {
	
	// ThreadLocal for parallel execution support
	private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
	public static Properties configProp;
	
	/**
	 * Initializes WebDriver based on browser configuration
	 * Supports: Chrome, Firefox, Edge
	 * 
	 * @param configProp Properties object containing configuration
	 * @return WebDriver instance
	 */
	public WebDriver initDriver(Properties configProp) {
		String browserName = configProp.getProperty("browser");
		String headless = configProp.getProperty("headless", "false");
		
		ChainTestListener.log("Starting browser: " + browserName);
		
		WebDriver driver = null;
		
		try {
			switch (browserName.toLowerCase().trim()) {
				case "chrome":
					WebDriverManager.chromedriver().setup();
					ChromeOptions chromeOptions = getChromeOptions(headless);
					driver = new ChromeDriver(chromeOptions);
					ChainTestListener.log("Chrome browser has been started");
					break;
	
				case "firefox":
					WebDriverManager.firefoxdriver().setup();
					FirefoxOptions firefoxOptions = getFirefoxOptions(headless);
					driver = new FirefoxDriver(firefoxOptions);
					ChainTestListener.log("Firefox browser has been started");
					break;
					
				case "edge":
					WebDriverManager.edgedriver().setup();
					EdgeOptions edgeOptions = getEdgeOptions(headless);
					driver = new EdgeDriver(edgeOptions);
					ChainTestListener.log("Edge browser has been started");
					break;
					
				default:
					String errorMsg = "Invalid browser: " + browserName + ". Please choose chrome/firefox/edge";
					ChainTestListener.log(errorMsg);
					throw new FrameworkException(errorMsg);
			}
			
			// Set ThreadLocal driver
			tlDriver.set(driver);
			
			// Configure driver
			driver.manage().deleteAllCookies();
			driver.manage().window().maximize();
			
			// Set timeouts
			int implicitWait = Integer.parseInt(configProp.getProperty("implicitWaitTime", "10"));
			int pageLoadTimeout = Integer.parseInt(configProp.getProperty("pageLoadTimeout", "30"));
			
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
			driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
			
			// Launch application
			String url = configProp.getProperty("url");
			driver.get(url);
			ChainTestListener.log("App has been launched using url: " + url);
			
		} catch (Exception e) {
			ChainTestListener.log("Failed to initialize driver: " + e.getMessage());
			throw new FrameworkException("Driver initialization failed: " + e.getMessage());
		}
		
		return getDriver();
	}
	
	/**
	 * Returns the ThreadLocal WebDriver instance
	 * Thread-safe method for parallel execution
	 * 
	 * @return WebDriver instance for current thread
	 */
	public static synchronized WebDriver getDriver() {
		return tlDriver.get();
	}
	
	/**
	 * Configures Chrome browser options
	 * 
	 * @param headless String indicating if headless mode should be enabled
	 * @return ChromeOptions configured options
	 */
	private ChromeOptions getChromeOptions(String headless) {
		ChromeOptions options = new ChromeOptions();
		
		if (headless.equalsIgnoreCase("true")) {
			options.addArguments("--headless");
			ChainTestListener.log("Running Chrome in headless mode");
		}
		
		// Additional Chrome options for stability
		options.addArguments("--disable-blink-features=AutomationControlled");
		options.addArguments("--disable-extensions");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");
		options.addArguments("--remote-allow-origins=*");
		
		return options;
	}
	
	/**
	 * Configures Firefox browser options
	 * 
	 * @param headless String indicating if headless mode should be enabled
	 * @return FirefoxOptions configured options
	 */
	private FirefoxOptions getFirefoxOptions(String headless) {
		FirefoxOptions options = new FirefoxOptions();
		
		if (headless.equalsIgnoreCase("true")) {
			options.addArguments("--headless");
			ChainTestListener.log("Running Firefox in headless mode");
		}
		
		return options;
	}
	
	/**
	 * Configures Edge browser options
	 * 
	 * @param headless String indicating if headless mode should be enabled
	 * @return EdgeOptions configured options
	 */
	private EdgeOptions getEdgeOptions(String headless) {
		EdgeOptions options = new EdgeOptions();
		
		if (headless.equalsIgnoreCase("true")) {
			options.addArguments("--headless");
			ChainTestListener.log("Running Edge in headless mode");
		}
		
		return options;
	}
	
	/**
	 * Initializes properties from config file
	 * Uses cross-platform file path handling
	 * 
	 * @return Properties object with configuration
	 */
	public Properties initProp() {
		FileInputStream fis = null;
		configProp = new Properties();
		
		try {
			// Cross-platform file path
			String configFilePath = Paths.get(System.getProperty("user.dir"), 
					"src", "test", "resources", "config", "qa.config.properties").toString();
			
			fis = new FileInputStream(configFilePath);
			configProp.load(fis);
			
			ChainTestListener.log("Properties file has been initialized from: " + configFilePath);
			
		} catch (FileNotFoundException e) {
			ChainTestListener.log("Config file not found: " + e.getMessage());
			throw new FrameworkException("Configuration file not found: " + e.getMessage());
		} catch (IOException e) {
			ChainTestListener.log("Error reading config file: " + e.getMessage());
			throw new FrameworkException("Error reading configuration: " + e.getMessage());
		} finally {
			if (fis != null) {
				try {
					fis.close();
				} catch (IOException e) {
					ChainTestListener.log("Error closing file stream: " + e.getMessage());
				}
			}
		}
		
		return configProp;
	}
	
	/**
	 * Initializes properties from specified environment config file
	 * 
	 * @param environment Environment name (qa, uat, prod, etc.)
	 * @return Properties object with configuration
	 */
	public Properties initProp(String environment) {
		FileInputStream fis = null;
		configProp = new Properties();
		
		try {
			String configFileName = environment + ".config.properties";
			String configFilePath = Paths.get(System.getProperty("user.dir"), 
					"src", "test", "resources", "config", configFileName).toString();
			
			fis = new FileInputStream(configFilePath);
			configProp.load(fis);
			
			ChainTestListener.log("Properties file has been initialized for environment: " + environment);
			
		} catch (FileNotFoundException e) {
			ChainTestListener.log("Config file not found for environment: " + environment);
			throw new FrameworkException("Configuration file not found for environment: " + environment);
		} catch (IOException e) {
			ChainTestListener.log("Error reading config file: " + e.getMessage());
			throw new FrameworkException("Error reading configuration: " + e.getMessage());
		} finally {
			if (fis != null) {
				try {
					fis.close();
				} catch (IOException e) {
					ChainTestListener.log("Error closing file stream: " + e.getMessage());
				}
			}
		}
		
		return configProp;
	}
	
	/**
	 * Captures screenshot for current driver instance
	 * 
	 * @return File object containing screenshot
	 */
	public File getScreenshotFile() {
		try {
			File srcFile = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.FILE);
			ChainTestListener.log("Screenshot captured successfully");
			return srcFile;
		} catch (Exception e) {
			ChainTestListener.log("Failed to capture screenshot: " + e.getMessage());
			throw new FrameworkException("Screenshot capture failed: " + e.getMessage());
		}
	}
	
	/**
	 * Captures screenshot with custom name
	 * 
	 * @param screenshotName Name for the screenshot
	 * @return File object containing screenshot
	 */
	public File getScreenshotFile(String screenshotName) {
		try {
			File srcFile = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.FILE);
			ChainTestListener.log("Screenshot captured: " + screenshotName);
			return srcFile;
		} catch (Exception e) {
			ChainTestListener.log("Failed to capture screenshot: " + e.getMessage());
			throw new FrameworkException("Screenshot capture failed: " + e.getMessage());
		}
	}
	
	/**
	 * Quits the driver and removes from ThreadLocal
	 * CRITICAL: Must be called to prevent resource leaks
	 */
	public static void quitDriver() {
		try {
			if (getDriver() != null) {
				getDriver().quit();
				ChainTestListener.log("Browser closed successfully");
			}
		} catch (Exception e) {
			ChainTestListener.log("Error while closing browser: " + e.getMessage());
		} finally {
			tlDriver.remove();
		}
	}
}
