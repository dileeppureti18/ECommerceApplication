package com.adactinhotelapp.listeners;

import org.testng.IRetryAnalyzer;

import org.testng.ITestResult;

import com.aventstack.chaintest.plugins.ChainTestListener;

/**
 * RetryAnalyzer for TestNG to automatically retry failed test cases
 * Helps handle flaky tests and intermittent failures
 * 
 * Usage:
 * @Test(retryAnalyzer = RetryAnalyzer.class)
 * public void testMethod() {
 *     // test code
 * }
 * 
 * Configuration:
 * - Set maxRetryCount in config or use default (2)
 * - Can be enabled/disabled via properties
 * 
 * @author Framework Team
 * @version 1.0
 */
public class RetryAnalyzer implements IRetryAnalyzer {
	
	private int retryCount = 0;
	private static final int maxRetryCount = 2; // Can be configured from properties
	
	/**
	 * Determines whether a test should be retried
	 * 
	 * @param result ITestResult of the test
	 * @return true if test should be retried, false otherwise
	 */
	@Override
	public boolean retry(ITestResult result) {
		if (retryCount < maxRetryCount) {
			retryCount++;
			ChainTestListener.log("Retrying test case: " + result.getName() + 
					" | Attempt: " + retryCount + " of " + maxRetryCount);
			return true;
		}
		
		ChainTestListener.log("Test case failed after " + maxRetryCount + " retries: " + result.getName());
		return false;
	}
	
	/**
	 * Gets the current retry count
	 * 
	 * @return current retry count
	 */
	public int getRetryCount() {
		return retryCount;
	}
	
	/**
	 * Gets the maximum retry count
	 * 
	 * @return maximum retry count
	 */
	public static int getMaxRetryCount() {
		return maxRetryCount;
	}
}
