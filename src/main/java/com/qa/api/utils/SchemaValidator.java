package com.qa.api.utils;

import io.restassured.response.Response;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class SchemaValidator {

	public static boolean validateSchema(Response response, String schemaFileName) {

		try {
			response.then().assertThat().body(matchesJsonSchemaInClasspath(schemaFileName));
			return true;
		} catch (AssertionError e) {
			System.err.println("Schema validation failed: " + e.getMessage());
		} catch (Exception e) {
			System.err.println("Error during schema validation: " + e.getMessage());
		}
		return false;

	}

}
