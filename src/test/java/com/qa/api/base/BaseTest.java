package com.qa.api.base;

import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;

import com.qa.api.client.RestClient;

/**
 * Base test class providing setup and teardown for all API tests.
 * Handles RestClient initialization and cleanup.
 */
public class BaseTest {
	
	protected static final String BASE_URL_HEROKU_BASIC_AUTH = "https://the-internet.herokuapp.com";
	protected static final String BASE_URL_GOREST="https://gorest.co.in";


	// ****** END POINTS *******//
	protected static final String HEROKU_BASIC_AUTH_ENDPOINT = "/basic_auth";
	protected static final String GOREST_USERS_ENDPOINT = "/public/v2/users";
	
	protected RestClient restClient;
	
	/**
	 * Setup method called before each test.
	 * Initializes RestClient and other test dependencies.
	 */
	@BeforeTest
	public void setup() {
		try {
			restClient = new RestClient();
			System.out.println("Test setup completed successfully");
		} catch (Exception e) {
			System.err.println("Error during test setup: " + e.getMessage());
			throw new RuntimeException("Failed to setup test", e);
		}
	}
	
	/**
	 * Teardown method called after each test.
	 * Performs cleanup and resource disposal.
	 */
	@AfterTest
	public void teardown() {
		try {
			// Clean up resources
			if (restClient != null) {
				restClient = null;
			}
			System.out.println("Test teardown completed successfully");
		} catch (Exception e) {
			System.err.println("Error during test teardown: " + e.getMessage());
		}
	}

}
