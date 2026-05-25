package com.qa.api.constants;

/**
 * Global constants for API Automation Framework
 */
public class APIConstants {

	// ========== HTTP Status Codes ==========
	public static final int HTTP_OK = 200;
	public static final int HTTP_CREATED = 201;
	public static final int HTTP_NO_CONTENT = 204;
	public static final int HTTP_BAD_REQUEST = 400;
	public static final int HTTP_UNAUTHORIZED = 401;
	public static final int HTTP_FORBIDDEN = 403;
	public static final int HTTP_NOT_FOUND = 404;
	public static final int HTTP_INTERNAL_ERROR = 500;

	// ========== Content Types ==========
	public static final String CONTENT_TYPE_JSON = "application/json";
	public static final String CONTENT_TYPE_XML = "application/xml";
	public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";
	public static final String CONTENT_TYPE_TEXT = "text/plain";

	// ========== Authorization Headers ==========
	public static final String HEADER_AUTHORIZATION = "Authorization";
	public static final String HEADER_BEARER_PREFIX = "Bearer ";
	public static final String HEADER_BASIC_PREFIX = "Basic ";
	public static final String HEADER_API_KEY = "X-goog-api-key";

	// ========== WireMock Configuration ==========
	public static final int WIREMOCK_PORT = 9099;
	public static final String WIREMOCK_HOST = "localhost";
	public static final String WIREMOCK_MOCK_FILES_DIR = "__files";

	// ========== Retry Configuration ==========
	public static final int RETRY_MAX_ATTEMPTS = 3;
	public static final long RETRY_WAIT_TIME_MS = 1000; // milliseconds

	// ========== Test Configuration ==========
	public static final String DEFAULT_ENV = "qa";
	public static final String ENV_PROPERTY = "env";
	public static final String CONFIG_FILE_PREFIX = "config_";
	public static final String CONFIG_FILE_SUFFIX = ".properties";

	// ========== OAuth2 Configuration ==========
	public static final String OAUTH2_GRANT_TYPE_PARAM = "grant_type";
	public static final String OAUTH2_CLIENT_ID_PARAM = "client_id";
	public static final String OAUTH2_CLIENT_SECRET_PARAM = "client_secret";

	// ========== Mock Data Locations ==========
	public static final String MOCK_USER_JSON = "mockuser.json";

	// ========== Timeouts (in seconds) ==========
	public static final int REQUEST_TIMEOUT = 30;
	public static final int CONNECT_TIMEOUT = 10;

	// ========== Log Messages ==========
	public static final String LOG_TEST_START = "Test: {} is starting";
	public static final String LOG_TEST_END = "Test: {} has completed";
	public static final String LOG_API_REQUEST = "Making {} request to: {}";
	public static final String LOG_API_RESPONSE = "Response Status: {}, Body: {}";
	public static final String LOG_AUTH_TYPE = "Auth Type: {}";

}
