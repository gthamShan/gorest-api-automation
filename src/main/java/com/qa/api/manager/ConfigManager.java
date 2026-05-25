package com.qa.api.manager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import com.qa.api.constants.APIConstants;
import com.qa.api.exceptions.APIException;

public class ConfigManager {

	private static Properties prop = new Properties();

	static {

		// mvn clean install -Denv=qa/dev/stage/uat/prod
		// mvn clean install -Denv=qa
		// mvn clean install -- by default , tcs should be executed on QA env

		String envName = System.getProperty(APIConstants.ENV_PROPERTY, APIConstants.DEFAULT_ENV).toLowerCase();
		System.out.println("Running Test Cases on env :" + envName);

		String fileName = APIConstants.CONFIG_FILE_PREFIX + envName + APIConstants.CONFIG_FILE_SUFFIX;

		InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(fileName);

		if (input != null) {
			try {
				prop.load(input);
				System.out.println("Config Properties ====> " + prop);
			} catch (IOException e) {
				throw new APIException("Failed to load configuration file: " + fileName, e);
			}
		} else {
			throw new APIException("Configuration file not found: " + fileName);
		}

	}
	
	/**
	 * Retrieves configuration value for the given key
	 * 
	 * @param key the configuration key
	 * @return the configuration value
	 * @throws APIException if key is not found in configuration
	 */
	public static String get(String key) {
		if (key == null || key.trim().isEmpty()) {
			throw new APIException("Configuration key cannot be null or empty");
		}
		
		String value = prop.getProperty(key);
		
		if (value == null || value.trim().isEmpty()) {
			throw new APIException("Configuration key not found or is empty: " + key);
		}
		
		return value;
	}

}
