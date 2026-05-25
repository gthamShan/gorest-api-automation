package com.qa.api.client;

import static io.restassured.RestAssured.expect;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

import java.io.File;
import java.util.Base64;
import java.util.Map;

import com.aventstack.chaintest.plugins.ChainTestListener;
import com.qa.api.constants.AuthType;
import com.qa.api.exceptions.APIException;
import com.qa.api.manager.ConfigManager;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

public class RestClient {

	private ResponseSpecification responseSpec200 = expect().statusCode(200);
	private ResponseSpecification responseSpec204 = expect().statusCode(204);
	private ResponseSpecification responseSpec200or404 = expect().statusCode(anyOf(equalTo(200), equalTo(404)));
	private ResponseSpecification responseSpec200or201 = expect().statusCode(anyOf(equalTo(200), equalTo(201)));

	private RequestSpecification setUpRequest(String baseURL, AuthType authType, ContentType contentType) {
		
		if (baseURL == null || baseURL.trim().isEmpty()) {
			throw new APIException("Base URL cannot be null or empty");
		}
		if (authType == null) {
			throw new APIException("Auth Type cannot be null");
		}
		if (contentType == null) {
			throw new APIException("Content Type cannot be null");
		}

		try {
			RequestSpecification requestSpec = RestAssured.given().log().all().baseUri(baseURL).contentType(contentType)
					.accept(contentType);

			switch (authType) {
			case BEARER_TOKEN:
				String bearerToken = ConfigManager.get("bearertoken");
				if (bearerToken == null || bearerToken.trim().isEmpty()) {
					throw new APIException("Bearer token not found in configuration");
				}
				requestSpec.header("Authorization", "Bearer " + bearerToken);
				break;
			case BASIC_AUTH:
				requestSpec.header("Authorization", "Basic " + generateBasicAuthToken());
				break;
			case API_KEY:
				String apiKey = ConfigManager.get("apikey");
				if (apiKey == null || apiKey.trim().isEmpty()) {
					throw new APIException("API key not found in configuration");
				}
				requestSpec.header("X-goog-api-key", apiKey);
				break;
			case NO_AUTH:
				System.out.println("Auth is not required....");
				break;
			default:
				System.out.println("this auth type is not supported...please pass the right authtype...");
				throw new APIException("=====INVALID AUTHTYPE=====");
			}

			return requestSpec;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error setting up request specification: " + e.getMessage());
		}

	}

	private String generateBasicAuthToken() {
		try {
			// admin:admin ==> YWRtaW46YWRtaW4=
			String username = ConfigManager.get("basicauthusername");
			String password = ConfigManager.get("basicauthpassword");
			
			if (username == null || username.trim().isEmpty()) {
				throw new APIException("Basic auth username not found in configuration");
			}
			if (password == null || password.trim().isEmpty()) {
				throw new APIException("Basic auth password not found in configuration");
			}
			
			String credentials = username.trim() + ":" + password.trim();
			return Base64.getEncoder().encodeToString(credentials.getBytes());
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error generating basic auth token: " + e.getMessage());
		}
	}

	private void applyParams(RequestSpecification request, Map<String, String> queryParams,
			Map<String, String> pathParams) {
		if (queryParams != null) {
			request.queryParams(queryParams);
		}
		if (pathParams != null) {
			request.pathParams(pathParams);
		}

	}

	/**
	 * This method is used to call GET APIs..
	 * 
	 * @param baseURL
	 * @param endPoint
	 * @param queryParams
	 * @param pathParams
	 * @param authType
	 * @param contentType
	 * @return it returns the GET API call response..
	 */

	public Response get(String baseURL, String endpoint, Map<String, String> queryParams,
			Map<String, String> pathParams, AuthType authType, ContentType contentType) {

		try {
			if (baseURL == null || baseURL.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endpoint == null || endpoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}

			RequestSpecification requestSpec = setUpRequest(baseURL, authType, contentType);
			applyParams(requestSpec, queryParams, pathParams);
			ChainTestListener.log("Full API url: " + baseURL + endpoint);
			ChainTestListener.log("Auth Type: " + authType);

			Response response = requestSpec.urlEncodingEnabled(false).get(endpoint).then().spec(responseSpec200or404)
					.extract().response();

			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during GET request: " + e.getMessage());
		}

	}

	/**
	 * this method is used to create a resource using post call method - accepts any
	 * type of request body except the file type
	 * 
	 * @param <T>
	 * @param baseUrl
	 * @param endPoint
	 * @param body
	 * @param queryParams
	 * @param pathParams
	 * @param authType
	 * @param contentType
	 * @return
	 */

	public <T> Response post(String baseUrl, String endPoint, T body, Map<String, String> queryParams,
			Map<String, String> pathParams, AuthType authType, ContentType contentType) {

		try {
			if (baseUrl == null || baseUrl.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endPoint == null || endPoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}
			if (body == null) {
				throw new APIException("Request body cannot be null");
			}

			RequestSpecification request = setUpRequest(baseUrl, authType, contentType);
			applyParams(request, queryParams, pathParams);
			ChainTestListener.log("Full API url: " + baseUrl + endPoint);
			ChainTestListener.log("Auth Type: " + authType);

			Response response = request.urlEncodingEnabled(false).body(body).post(endPoint).then()
					.spec(responseSpec200or201).extract().response();
			response.prettyPrint();
			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during POST request: " + e.getMessage());
		}

	}

	/**
	 * this method is used to create a resource using post call method - accepts the
	 * file type body
	 * 
	 * @param baseUrl
	 * @param endPoint
	 * @param file
	 * @param queryParams
	 * @param pathParams
	 * @param authType
	 * @param contentType
	 * @return
	 */
	public Response post(String baseUrl, String endPoint, File file, Map<String, String> queryParams,
			Map<String, String> pathParams, AuthType authType, ContentType contentType) {

		try {
			if (baseUrl == null || baseUrl.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endPoint == null || endPoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}
			if (file == null) {
				throw new APIException("File cannot be null");
			}
			if (!file.exists()) {
				throw new APIException("File does not exist: " + file.getAbsolutePath());
			}

			RequestSpecification request = setUpRequest(baseUrl, authType, contentType);
			applyParams(request, queryParams, pathParams);
			ChainTestListener.log("Full API url: " + baseUrl + endPoint);
			ChainTestListener.log("Auth Type: " + authType);

			Response response = request.urlEncodingEnabled(false).body(file).post(endPoint).then()
					.spec(responseSpec200or201).extract().response();
			response.prettyPrint();
			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during POST request with file: " + e.getMessage());
		}

	}

	/**
	 * this method is used to get the access token for Oauth2.0 based apis.
	 * 
	 * @param baseUrl
	 * @param endPoint
	 * @param clientId
	 * @param clientSecret
	 * @param grantType
	 * @param contentType
	 * @return this will return a response with access token
	 */
	public Response post(String baseUrl, String endPoint, String clientId, String clientSecret, String grantType,
			ContentType contentType) {

		try {
			if (baseUrl == null || baseUrl.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endPoint == null || endPoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}
			if (clientId == null || clientId.trim().isEmpty()) {
				throw new APIException("Client ID cannot be null or empty");
			}
			if (clientSecret == null || clientSecret.trim().isEmpty()) {
				throw new APIException("Client Secret cannot be null or empty");
			}
			if (grantType == null || grantType.trim().isEmpty()) {
				throw new APIException("Grant Type cannot be null or empty");
			}

			Response response = RestAssured.given().contentType(contentType).formParam("grant_type", grantType)
					.formParam("client_id", clientId).formParam("client_secret", clientSecret).when()
					.urlEncodingEnabled(false).post(baseUrl + endPoint);
			response.prettyPrint();
			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during OAuth2 POST request: " + e.getMessage());
		}

	}

	/**
	 * this method is used to update a resource using put call method
	 * 
	 * @param <T>
	 * @param baseUrl
	 * @param endPoint
	 * @param body
	 * @param queryParams
	 * @param pathParams
	 * @param authType
	 * @param contentType
	 * @return
	 */
	public <T> Response patch(String baseUrl, String endPoint, T body, Map<String, String> queryParams,
			Map<String, String> pathParams, AuthType authType, ContentType contentType) {

		try {
			if (baseUrl == null || baseUrl.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endPoint == null || endPoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}
			if (body == null) {
				throw new APIException("Request body cannot be null");
			}

			RequestSpecification request = setUpRequest(baseUrl, authType, contentType);
			applyParams(request, queryParams, pathParams);
			ChainTestListener.log("Full API url: " + baseUrl + endPoint);
			ChainTestListener.log("Auth Type: " + authType);

			Response response = request.urlEncodingEnabled(false).body(body).patch(endPoint).then()
					.spec(responseSpec200or201).extract().response();
			response.prettyPrint();
			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during PATCH request: " + e.getMessage());
		}

	}

	/**
	 * this method is used to delete a resource using delete call method
	 * 
	 * @param baseUrl
	 * @param endPoint
	 * @param authType
	 * @param contentType
	 * @return
	 */
	public Response delete(String baseUrl, String endPoint, AuthType authType, ContentType contentType) {

		try {
			if (baseUrl == null || baseUrl.trim().isEmpty()) {
				throw new APIException("Base URL cannot be null or empty");
			}
			if (endPoint == null || endPoint.trim().isEmpty()) {
				throw new APIException("Endpoint cannot be null or empty");
			}

			RequestSpecification request = setUpRequest(baseUrl, authType, contentType);
			ChainTestListener.log("Full API url: " + baseUrl + endPoint);
			ChainTestListener.log("Auth Type: " + authType);

			Response response = request.urlEncodingEnabled(false).delete(endPoint).then().spec(responseSpec204)
					.extract().response();
			response.prettyPrint();
			return response;
		} catch (APIException e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during DELETE request: " + e.getMessage());
		}

	}

}
