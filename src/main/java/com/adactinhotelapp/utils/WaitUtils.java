package com.adactinhotelapp.utils;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.adactinhotelapp.exceptions.FrameworkException;
import com.aventstack.chaintest.plugins.ChainTestListener;

/**
 * Utility class for handling various wait strategies in Selenium
 * Provides methods for explicit waits, fluent waits, and custom wait conditions
 * 
 * Benefits:
 * - Reduces flaky tests
 * - Better synchronization
 * - Improved test stability
 * - Reusable wait methods
 * 
 * @author Framework Team
 * @version 1.0
 */
public class WaitUtils {
	
	private WebDriver driver;
	private WebDriverWait wait;
	private static final int DEFAULT_TIMEOUT = 30;
	private static final int DEFAULT_POLLING = 2;
	
	/**
	 * Constructor with default timeout
	 * 
	 * @param driver WebDriver instance
	 */
	public WaitUtils(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
	}
	
	/**
	 * Constructor with custom timeout
	 * 
	 * @param driver WebDriver instance
	 * @param timeoutInSeconds Custom timeout in seconds
	 */
	public WaitUtils(WebDriver driver, int timeoutInSeconds) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
	}
	
	// ============== VISIBILITY WAITS ==============
	
	/**
	 * Wait for element to be visible (By locator)
	 * 
	 * @param locator By locator of the element
	 * @return WebElement once visible
	 */
	public WebElement waitForElementVisible(By locator) {
		try {
			ChainTestListener.log("Waiting for element to be visible: " + locator);
			return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		} catch (Exception e) {
			String errorMsg = "Element not visible within timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for element to be visible (WebElement)
	 * 
	 * @param element WebElement
	 * @return WebElement once visible
	 */
	public WebElement waitForElementVisible(WebElement element) {
		try {
			ChainTestListener.log("Waiting for element to be visible");
			return wait.until(ExpectedConditions.visibilityOf(element));
		} catch (Exception e) {
			String errorMsg = "Element not visible within timeout";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for all elements to be visible
	 * 
	 * @param locator By locator of the elements
	 * @return List of WebElements once visible
	 */
	public List<WebElement> waitForElementsVisible(By locator) {
		try {
			ChainTestListener.log("Waiting for elements to be visible: " + locator);
			return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
		} catch (Exception e) {
			String errorMsg = "Elements not visible within timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== CLICKABILITY WAITS ==============
	
	/**
	 * Wait for element to be clickable (By locator)
	 * 
	 * @param locator By locator of the element
	 * @return WebElement once clickable
	 */
	public WebElement waitForElementClickable(By locator) {
		try {
			ChainTestListener.log("Waiting for element to be clickable: " + locator);
			return wait.until(ExpectedConditions.elementToBeClickable(locator));
		} catch (Exception e) {
			String errorMsg = "Element not clickable within timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for element to be clickable (WebElement)
	 * 
	 * @param element WebElement
	 * @return WebElement once clickable
	 */
	public WebElement waitForElementClickable(WebElement element) {
		try {
			ChainTestListener.log("Waiting for element to be clickable");
			return wait.until(ExpectedConditions.elementToBeClickable(element));
		} catch (Exception e) {
			String errorMsg = "Element not clickable within timeout";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== PRESENCE WAITS ==============
	
	/**
	 * Wait for element to be present in DOM
	 * 
	 * @param locator By locator of the element
	 * @return WebElement once present
	 */
	public WebElement waitForElementPresent(By locator) {
		try {
			ChainTestListener.log("Waiting for element to be present: " + locator);
			return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		} catch (Exception e) {
			String errorMsg = "Element not present within timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for all elements to be present in DOM
	 * 
	 * @param locator By locator of the elements
	 * @return List of WebElements once present
	 */
	public List<WebElement> waitForElementsPresent(By locator) {
		try {
			ChainTestListener.log("Waiting for elements to be present: " + locator);
			return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
		} catch (Exception e) {
			String errorMsg = "Elements not present within timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== INVISIBILITY WAITS ==============
	
	/**
	 * Wait for element to be invisible
	 * 
	 * @param locator By locator of the element
	 * @return boolean true if element is invisible
	 */
	public boolean waitForElementInvisible(By locator) {
		try {
			ChainTestListener.log("Waiting for element to be invisible: " + locator);
			return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
		} catch (Exception e) {
			String errorMsg = "Element still visible after timeout: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for element to be invisible (WebElement)
	 * 
	 * @param element WebElement
	 * @return boolean true if element is invisible
	 */
	public boolean waitForElementInvisible(WebElement element) {
		try {
			ChainTestListener.log("Waiting for element to be invisible");
			return wait.until(ExpectedConditions.invisibilityOf(element));
		} catch (Exception e) {
			String errorMsg = "Element still visible after timeout";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== TEXT WAITS ==============
	
	/**
	 * Wait for specific text to be present in element
	 * 
	 * @param locator By locator of the element
	 * @param text Expected text
	 * @return boolean true if text is present
	 */
	public boolean waitForTextToBePresentInElement(By locator, String text) {
		try {
			ChainTestListener.log("Waiting for text '" + text + "' in element: " + locator);
			return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
		} catch (Exception e) {
			String errorMsg = "Text '" + text + "' not present in element: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for specific text to be present in element value
	 * 
	 * @param locator By locator of the element
	 * @param text Expected text
	 * @return boolean true if text is present in value
	 */
	public boolean waitForTextToBePresentInElementValue(By locator, String text) {
		try {
			ChainTestListener.log("Waiting for text '" + text + "' in element value: " + locator);
			return wait.until(ExpectedConditions.textToBePresentInElementValue(locator, text));
		} catch (Exception e) {
			String errorMsg = "Text '" + text + "' not present in element value: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== ALERT WAITS ==============
	
	/**
	 * Wait for alert to be present
	 * 
	 * @return Alert object
	 */
	public Alert waitForAlertPresent() {
		try {
			ChainTestListener.log("Waiting for alert to be present");
			return wait.until(ExpectedConditions.alertIsPresent());
		} catch (Exception e) {
			String errorMsg = "Alert not present within timeout";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== FRAME WAITS ==============
	
	/**
	 * Wait for frame to be available and switch to it
	 * 
	 * @param locator By locator of the frame
	 * @return WebDriver focused on the frame
	 */
	public WebDriver waitForFrameAndSwitch(By locator) {
		try {
			ChainTestListener.log("Waiting for frame and switching: " + locator);
			return wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
		} catch (Exception e) {
			String errorMsg = "Frame not available: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for frame to be available and switch to it (by index)
	 * 
	 * @param frameIndex Index of the frame
	 * @return WebDriver focused on the frame
	 */
	public WebDriver waitForFrameAndSwitch(int frameIndex) {
		try {
			ChainTestListener.log("Waiting for frame and switching: index " + frameIndex);
			return wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameIndex));
		} catch (Exception e) {
			String errorMsg = "Frame not available at index: " + frameIndex;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== PAGE LOAD WAITS ==============
	
	/**
	 * Wait for page to load completely
	 */
	public void waitForPageLoad() {
		try {
			ChainTestListener.log("Waiting for page to load completely");
			wait.until((ExpectedCondition<Boolean>) driver -> 
				((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));
		} catch (Exception e) {
			String errorMsg = "Page did not load within timeout";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for jQuery to load (if present on page)
	 */
	public void waitForJQueryLoad() {
		try {
			ChainTestListener.log("Waiting for jQuery to load");
			wait.until((ExpectedCondition<Boolean>) driver -> {
				JavascriptExecutor js = (JavascriptExecutor) driver;
				return (Boolean) js.executeScript("return (typeof jQuery != 'undefined' && jQuery.active == 0)");
			});
		} catch (Exception e) {
			ChainTestListener.log("jQuery not present or did not load: " + e.getMessage());
		}
	}
	
	/**
	 * Wait for Angular to load (if present on page)
	 */
	public void waitForAngularLoad() {
		try {
			ChainTestListener.log("Waiting for Angular to load");
			wait.until((ExpectedCondition<Boolean>) driver -> {
				JavascriptExecutor js = (JavascriptExecutor) driver;
				return (Boolean) js.executeScript(
					"return (typeof angular !== 'undefined') && angular.element(document).injector().get('$http').pendingRequests.length === 0"
				);
			});
		} catch (Exception e) {
			ChainTestListener.log("Angular not present or did not load: " + e.getMessage());
		}
	}
	
	// ============== FLUENT WAIT ==============
	
	/**
	 * Create a fluent wait with custom polling interval
	 * 
	 * @param locator By locator of the element
	 * @param timeoutSeconds Timeout in seconds
	 * @param pollingSeconds Polling interval in seconds
	 * @return WebElement once visible
	 */
	public WebElement fluentWaitForElement(By locator, int timeoutSeconds, int pollingSeconds) {
		try {
			ChainTestListener.log("Using fluent wait for element: " + locator);
			FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
					.withTimeout(Duration.ofSeconds(timeoutSeconds))
					.pollingEvery(Duration.ofSeconds(pollingSeconds))
					.ignoring(org.openqa.selenium.NoSuchElementException.class);
			
			return fluentWait.until(driver -> driver.findElement(locator));
		} catch (Exception e) {
			String errorMsg = "Element not found with fluent wait: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== CUSTOM WAITS ==============
	
	/**
	 * Wait for element attribute to contain specific value
	 * 
	 * @param locator By locator of the element
	 * @param attribute Attribute name
	 * @param value Expected value
	 * @return boolean true if attribute contains value
	 */
	public boolean waitForAttributeContains(By locator, String attribute, String value) {
		try {
			ChainTestListener.log("Waiting for attribute '" + attribute + "' to contain '" + value + "'");
			return wait.until(ExpectedConditions.attributeContains(locator, attribute, value));
		} catch (Exception e) {
			String errorMsg = "Attribute '" + attribute + "' does not contain '" + value + "'";
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for specific number of elements to be present
	 * 
	 * @param locator By locator of the elements
	 * @param count Expected count
	 * @return List of WebElements
	 */
	public List<WebElement> waitForNumberOfElementsToBePresent(By locator, int count) {
		try {
			ChainTestListener.log("Waiting for " + count + " elements: " + locator);
			wait.until(ExpectedConditions.numberOfElementsToBe(locator, count));
			return driver.findElements(locator);
		} catch (Exception e) {
			String errorMsg = "Expected " + count + " elements not found: " + locator;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for URL to contain specific text
	 * 
	 * @param urlFraction URL text to wait for
	 * @return boolean true if URL contains text
	 */
	public boolean waitForUrlContains(String urlFraction) {
		try {
			ChainTestListener.log("Waiting for URL to contain: " + urlFraction);
			return wait.until(ExpectedConditions.urlContains(urlFraction));
		} catch (Exception e) {
			String errorMsg = "URL does not contain: " + urlFraction;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	/**
	 * Wait for title to contain specific text
	 * 
	 * @param titleFraction Title text to wait for
	 * @return boolean true if title contains text
	 */
	public boolean waitForTitleContains(String titleFraction) {
		try {
			ChainTestListener.log("Waiting for title to contain: " + titleFraction);
			return wait.until(ExpectedConditions.titleContains(titleFraction));
		} catch (Exception e) {
			String errorMsg = "Title does not contain: " + titleFraction;
			ChainTestListener.log(errorMsg);
			throw new FrameworkException(errorMsg, e);
		}
	}
	
	// ============== HARD WAIT (USE SPARINGLY) ==============
	
	/**
	 * Hard wait - Thread.sleep (Use only when absolutely necessary)
	 * 
	 * @param seconds Number of seconds to wait
	 */
	public void hardWait(int seconds) {
		try {
			ChainTestListener.log("Hard wait for " + seconds + " seconds");
			Thread.sleep(seconds * 1000);
		} catch (InterruptedException e) {
			ChainTestListener.log("Hard wait interrupted: " + e.getMessage());
			Thread.currentThread().interrupt();
		}
	}
}
