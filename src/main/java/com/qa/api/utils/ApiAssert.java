package com.qa.api.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qa.api.exceptions.APIException;

/**
 * Utility class for API response assertions and validations. Provides methods
 * to assert JSON content, status codes, and response fields.
 */
public class ApiAssert {

	private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Asserts that two JSON strings are equal. Works flawlessly with both 
     * JSON arrays and objects.
     * * @param actualJson   the actual JSON response
     * @param expectedJson the expected JSON response
     * @throws APIException if JSON parsing fails or assertion fails
     */
    public static void assertJsonEquals(String actualJson, String expectedJson) {
        if (actualJson == null || actualJson.trim().isEmpty()) {
            throw new APIException("Actual JSON cannot be null or empty");
        }
        if (expectedJson == null || expectedJson.trim().isEmpty()) {
            throw new APIException("Expected JSON cannot be null or empty");
        }

        try {
            // Read as generic JsonNode instead of forcing a List
            JsonNode actualNode = mapper.readTree(actualJson);
            JsonNode expectedNode = mapper.readTree(expectedJson);

            // Jackson's JsonNode.equals() performs a deep, order-independent 
            // comparison for objects (though array order still matters).
            if (!actualNode.equals(expectedNode)) {
                throw new AssertionError(String.format(
                    "JSON body mismatch.%nExpected: %s%nActual: %s", expectedNode, actualNode));
            }

        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
        	System.err.println("!!! JACKSON CRASHED !!!");
            System.err.println("String that failed to parse was literal text: " + actualJson);
            
            throw new APIException("Error during JSON assertion: " + e.getMessage(), e);
        }
    }

	/**
	 * Asserts that actual JSON contains expected field with specific value.
	 * 
	 * @param actualJson    the actual JSON response
	 * @param fieldName     the field name to check (supports nested fields with
	 *                      dots: "user.name")
	 * @param expectedValue the expected value
	 * @throws APIException if validation fails
	 */
	public static void assertJsonField(String actualJson, String fieldName, Object expectedValue) {
		if (actualJson == null || actualJson.trim().isEmpty()) {
			throw new APIException("Actual JSON cannot be null or empty");
		}
		if (fieldName == null || fieldName.trim().isEmpty()) {
			throw new APIException("Field name cannot be null or empty");
		}

		try {
			JsonNode jsonNode = mapper.readTree(actualJson);
			JsonNode fieldNode = getNestedField(jsonNode, fieldName);

			if (fieldNode == null) {
				throw new AssertionError("Field '" + fieldName + "' not found in JSON response");
			}

			Object actualValue = mapper.treeToValue(fieldNode, Object.class);
			assertThat("Field '" + fieldName + "' value mismatch", actualValue, is(expectedValue));

		} catch (AssertionError e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during JSON field assertion: " + e.getMessage(), e);
		}
	}

	/**
	 * Asserts that actual JSON contains a specific field.
	 * 
	 * @param actualJson the actual JSON response
	 * @param fieldName  the field name to check (supports nested fields with dots:
	 *                   "user.name")
	 * @throws APIException if field is not found
	 */
	public static void assertJsonFieldExists(String actualJson, String fieldName) {
		if (actualJson == null || actualJson.trim().isEmpty()) {
			throw new APIException("Actual JSON cannot be null or empty");
		}
		if (fieldName == null || fieldName.trim().isEmpty()) {
			throw new APIException("Field name cannot be null or empty");
		}

		try {
			JsonNode jsonNode = mapper.readTree(actualJson);
			JsonNode fieldNode = getNestedField(jsonNode, fieldName);

			assertThat("Field '" + fieldName + "' should exist in JSON response", fieldNode, is(notNullValue()));

		} catch (AssertionError e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error checking JSON field existence: " + e.getMessage(), e);
		}
	}

	/**
	 * Asserts that a JSON array contains a specific value.
	 * 
	 * @param actualJson the actual JSON response containing an array
	 * @param fieldName  the field name of the array (supports nested fields)
	 * @param value      the value to search for in the array
	 * @throws APIException if array doesn't contain the value
	 */
	public static void assertJsonArrayContains(String actualJson, String fieldName, Object value) {
		if (actualJson == null || actualJson.trim().isEmpty()) {
			throw new APIException("Actual JSON cannot be null or empty");
		}
		if (fieldName == null || fieldName.trim().isEmpty()) {
			throw new APIException("Field name cannot be null or empty");
		}

		try {
			JsonNode jsonNode = mapper.readTree(actualJson);
			JsonNode arrayNode = getNestedField(jsonNode, fieldName);

			if (arrayNode == null || !arrayNode.isArray()) {
				throw new AssertionError("Field '" + fieldName + "' is not an array or doesn't exist");
			}

			List<?> arrayList = mapper.treeToValue(arrayNode, List.class);
			assertThat("Array '" + fieldName + "' should contain value: " + value, arrayList,
					hasItem(containsString(value.toString())));

		} catch (AssertionError e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during JSON array assertion: " + e.getMessage(), e);
		}
	}

	/**
	 * Asserts that a JSON array has a specific size.
	 * 
	 * @param actualJson   the actual JSON response containing an array
	 * @param fieldName    the field name of the array (supports nested fields)
	 * @param expectedSize the expected array size
	 * @throws APIException if size doesn't match
	 */
	public static void assertJsonArraySize(String actualJson, String fieldName, int expectedSize) {
		if (actualJson == null || actualJson.trim().isEmpty()) {
			throw new APIException("Actual JSON cannot be null or empty");
		}
		if (fieldName == null || fieldName.trim().isEmpty()) {
			throw new APIException("Field name cannot be null or empty");
		}
		if (expectedSize < 0) {
			throw new APIException("Expected size cannot be negative");
		}

		try {
			JsonNode jsonNode = mapper.readTree(actualJson);
			JsonNode arrayNode = getNestedField(jsonNode, fieldName);

			if (arrayNode == null || !arrayNode.isArray()) {
				throw new AssertionError("Field '" + fieldName + "' is not an array or doesn't exist");
			}

			int actualSize = arrayNode.size();
			assertThat("Array '" + fieldName + "' size mismatch", actualSize, is(expectedSize));

		} catch (AssertionError e) {
			throw e;
		} catch (Exception e) {
			throw new APIException("Error during JSON array size assertion: " + e.getMessage(), e);
		}
	}

	/**
	 * Helper method to get nested field from JSON node. Supports dot notation for
	 * nested fields (e.g., "user.profile.name")
	 * 
	 * @param node      the JSON node
	 * @param fieldName the field name with optional dot notation
	 * @return the field node or null if not found
	 */
	private static JsonNode getNestedField(JsonNode node, String fieldName) {
		String[] fields = fieldName.split("\\.");
		JsonNode current = node;

		for (String field : fields) {
			if (current == null) {
				return null;
			}
			current = current.get(field);
		}

		return current;
	}

}
