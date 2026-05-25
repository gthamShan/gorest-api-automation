package com.qa.api.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.qa.api.constants.APIConstants;

/**
 * Retry analyzer for failed test cases.
 * Automatically retries failed tests up to the configured maximum attempts.
 */
public class Retry implements IRetryAnalyzer {
	
	private int count = 0;
	private int maxTry = APIConstants.RETRY_MAX_ATTEMPTS;

	/**
	 * Determines if a test should be retried based on its result and retry count
	 * 
	 * @param iTestResult the test result
	 * @return true if test should be retried, false otherwise
	 */
	@Override
	public boolean retry(ITestResult iTestResult) {
		if (!iTestResult.isSuccess()) {
			if (count < maxTry) {
				count++;
				System.out.println("Retrying test: " + iTestResult.getName() + 
					" (Attempt " + (count + 1) + " of " + (maxTry + 1) + ")");
				iTestResult.setStatus(ITestResult.FAILURE);
				return true;
			} else {
				iTestResult.setStatus(ITestResult.FAILURE);
				System.out.println("Test: " + iTestResult.getName() + 
					" failed after " + (maxTry + 1) + " attempts");
			}
		} else {
			iTestResult.setStatus(ITestResult.SUCCESS);
		}
		return false;
	}

}
