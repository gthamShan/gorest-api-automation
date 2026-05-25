# Advanced API Automation Framework

A comprehensive, production-ready API automation framework built with RestAssured, TestNG, and Java 11.

## 📋 Table of Contents

- [Overview](#overview)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running Tests](#running-tests)
- [Features](#features)
- [Reporting](#reporting)
- [Troubleshooting](#troubleshooting)

---

## Overview

This framework provides a robust foundation for API testing with:

- **Multiple Authentication Types**: Bearer Token, Basic Auth, API Key, OAuth2
- **Automatic Retry Logic**: Configurable test retry mechanism for flaky tests
- **API Mocking**: WireMock integration for unit-level testing
- **Data Models**: POJOs with Lombok for JSON serialization
- **Configuration Management**: Environment-based configuration (QA, DEV, STAGE, UAT, PROD)
- **Test Reporting**: Allure and TestNG HTML reports
- **Exception Handling**: Custom exception handling with proper error messages

---

## Project Structure

```
AdvancedAPIAutomationFramework/
├── src/
│   ├── main/
│   │   └── java/com/qa/api/
│   │       ├── client/
│   │       │   └── RestClient.java          # REST API client with HTTP methods
│   │       ├── constants/
│   │       │   ├── AuthType.java            # Authentication type enum
│   │       │   └── APIConstants.java        # Global constants
│   │       ├── exceptions/
│   │       │   └── APIException.java        # Custom exception class
│   │       ├── listeners/
│   │       │   ├── Retry.java               # Automatic retry mechanism
│   │       │   └── AnnotationTransformer.java  # TestNG listener
│   │       ├── manager/
│   │       │   └── ConfigManager.java       # Configuration management
│   │       ├── mocking/
│   │       │   ├── WireMockSetup.java       # WireMock server setup
│   │       │   └── APIMocks.java            # API mock definitions
│   │       └── pojo/
│   │           ├── User.java                # User data model
│   │           └── Product.java             # Product data model
│   │
│   ├── test/
│   │   ├── java/com/qa/api/
│   │   │   ├── auth/tests/
│   │   │   │   └── BasicAuthAPITest.java    # Basic auth test example
│   │   │   └── base/
│   │   │       └── BaseTest.java            # Base test class with setup/teardown
│   │   │
│   │   └── resources/
│   │       ├── config_qa.properties         # QA environment config
│   │       ├── config_dev.properties        # DEV environment config
│   │       ├── config_stage.properties      # STAGE environment config
│   │       ├── config_uat.properties        # UAT environment config
│   │       ├── config_prod.properties       # PROD environment config
│   │       ├── testng.xml                   # TestNG suite configuration
│   │       └── __files/                     # WireMock mock JSON files
│   │           └── mockuser.json
│   │
│   └── pom.xml                              # Maven project configuration

├── test-output/                             # TestNG reports
├── allure-results/                          # Allure report data
├── CODE_REVIEW_REPORT.md                    # Code review findings
└── README.md                                # This file
```

---

## Prerequisites

### Required

- **Java 11 or higher**
  ```bash
  java -version
  ```

- **Maven 3.6.0 or higher**
  ```bash
  mvn -version
  ```

### Optional

- **IDE**: Eclipse, IntelliJ IDEA, or Visual Studio Code
- **Git**: For version control
- **Allure Commandline**: For better report visualization

---

## Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd AdvancedAPIAutomationFramework
```

### 2. Install Dependencies

```bash
mvn clean install
```

This will download all required dependencies defined in `pom.xml`.

### 3. Verify Installation

```bash
mvn --version
java -version
```

---

## Configuration

### Environment Configuration Files

Configuration files are located in `src/test/resources/`:

- **config_qa.properties** - QA environment (default)
- **config_dev.properties** - Development environment
- **config_stage.properties** - Staging environment
- **config_uat.properties** - UAT environment
- **config_prod.properties** - Production environment

### Example Configuration Format

```properties
# API Endpoints
base.url=https://api.example.com

# Authentication
bearertoken=your_bearer_token_here
apikey=your_api_key_here
basicauthusername=admin
basicauthpassword=password123

# Timeouts
request.timeout=30
connect.timeout=10
```

### Switching Environments

Use Maven properties to switch environments:

```bash
# Run on QA (default)
mvn clean test

# Run on DEV
mvn clean test -Denv=dev

# Run on STAGE
mvn clean test -Denv=stage

# Run on UAT
mvn clean test -Denv=uat

# Run on PROD
mvn clean test -Denv=prod
```

---

## Running Tests

### Run All Tests

```bash
mvn clean test
```

### Run Specific Test Class

```bash
mvn clean test -Dtest=BasicAuthAPITest
```

### Run with Specific Suite

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml
```

### Run with Parallel Execution

The framework is configured to run 3 threads in parallel (see `pom.xml`):

```bash
mvn clean test -Dthreads=5
```

### Run on Specific Environment

```bash
mvn clean test -Denv=prod -Dtest=BasicAuthAPITest
```

---

## Features

### 1. **RestClient - REST API Operations**

```java
// GET request
Response response = restClient.get(
    baseUrl, 
    endpoint, 
    queryParams, 
    pathParams, 
    AuthType.BEARER_TOKEN, 
    ContentType.JSON
);

// POST request with body
Response response = restClient.post(
    baseUrl, 
    endpoint, 
    requestBody, 
    queryParams, 
    pathParams, 
    AuthType.BASIC_AUTH, 
    ContentType.JSON
);

// POST with File
Response response = restClient.post(
    baseUrl, 
    endpoint, 
    file, 
    queryParams, 
    pathParams, 
    AuthType.API_KEY, 
    ContentType.JSON
);

// PATCH request
Response response = restClient.patch(
    baseUrl, 
    endpoint, 
    requestBody, 
    queryParams, 
    pathParams, 
    AuthType.NO_AUTH, 
    ContentType.JSON
);

// DELETE request
Response response = restClient.delete(
    baseUrl, 
    endpoint, 
    AuthType.BEARER_TOKEN, 
    ContentType.JSON
);
```

### 2. **Authentication Types**

```java
// Bearer Token
restClient.get(url, endpoint, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);

// Basic Authentication
restClient.get(url, endpoint, null, null, AuthType.BASIC_AUTH, ContentType.JSON);

// API Key
restClient.get(url, endpoint, null, null, AuthType.API_KEY, ContentType.JSON);

// No Authentication
restClient.get(url, endpoint, null, null, AuthType.NO_AUTH, ContentType.JSON);

// OAuth2
Response response = restClient.post(
    baseUrl, 
    endpoint, 
    clientId, 
    clientSecret, 
    "client_credentials", 
    ContentType.JSON
);
```

### 3. **Automatic Retry on Failure**

Tests automatically retry up to 3 times on failure (configurable in `APIConstants.RETRY_MAX_ATTEMPTS`).

```bash
# Output shows retry attempts:
# Retrying test: basicAuthTest (Attempt 2 of 4)
# Retrying test: basicAuthTest (Attempt 3 of 4)
```

### 4. **Exception Handling**

The framework throws custom `APIException` with meaningful error messages:

```java
// Missing configuration
throw new APIException("Configuration key not found: bearertoken");

// Invalid parameters
throw new APIException("Base URL cannot be null or empty");

// Chain exceptions with cause
throw new APIException("Error setting up request: " + e.getMessage(), e);
```

### 5. **API Mocking with WireMock**

```java
// Start WireMock server
WireMockSetup.startWireMockServer();

// Define mocks
APIMocks.defineGetUserMock();
APIMocks.defineCreateUserMock();

// Stop server
WireMockSetup.stopWireMockServer();
```

### 6. **Data Models (POJOs)**

```java
// User model
User user = User.builder()
    .id(1)
    .name("John Doe")
    .email("john@example.com")
    .gender("MALE")
    .status("active")
    .build();

// Product model
Product product = Product.builder()
    .id(1)
    .title("Laptop")
    .price(999.99)
    .category("Electronics")
    .build();

// Post user
restClient.post(url, "/users", user, null, null, AuthType.BEARER_TOKEN, ContentType.JSON);
```

---

## Reporting

### TestNG HTML Reports

After test execution, view reports at:

```
target/surefire-reports/
test-output/index.html
```

### Allure Reports

Generate Allure reports:

```bash
# Generate report
mvn allure:report

# Serve report locally
mvn allure:serve
```

---

## Writing New Tests

### Step 1: Create Test Class

```java
package com.qa.api.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.qa.api.base.BaseTest;
import com.qa.api.constants.AuthType;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class MyAPITest extends BaseTest {
    
    @Test
    public void testGetUser() {
        // Arrange
        String endpoint = "/users/1";
        
        // Act
        Response response = restClient.get(
            BASE_URL, 
            endpoint, 
            null, 
            null, 
            AuthType.BEARER_TOKEN, 
            ContentType.JSON
        );
        
        // Assert
        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.getBody());
    }
}
```

### Step 2: Add Test Configuration

Update `src/test/resources/testng.xml`:

```xml
<test name="User Tests">
    <classes>
        <class name="com.qa.api.tests.MyAPITest" />
    </classes>
</test>
```

### Step 3: Run Test

```bash
mvn clean test -Dtest=MyAPITest
```

---

## Troubleshooting

### Issue: Configuration File Not Found

**Error:**
```
APIException: Configuration file not found: config_qa.properties
```

**Solution:**
1. Ensure file exists in `src/test/resources/`
2. File naming format: `config_{env}.properties`
3. Run: `mvn clean test` (ensure resources are copied)

### Issue: Authentication Failed

**Error:**
```
APIException: Bearer token not found in configuration
```

**Solution:**
1. Check configuration file for correct key name
2. Verify token value is not empty
3. Correct key names:
   - `bearertoken` (Bearer Token)
   - `basicauthusername` / `basicauthpassword` (Basic Auth)
   - `apikey` (API Key)

### Issue: WireMock Port Already in Use

**Error:**
```
Address already in use: bind
```

**Solution:**
1. Kill process using port 9099: `netstat -ano | findstr :9099`
2. Or change port in `APIConstants.WIREMOCK_PORT`

### Issue: Tests Timeout

**Error:**
```
Read timed out
```

**Solution:**
1. Increase timeout in `APIConstants.REQUEST_TIMEOUT`
2. Check network connectivity
3. Verify API is responding

---

## Best Practices

1. **Organize Tests**: Group related tests in separate classes
2. **Use Constants**: Reference `APIConstants` instead of hardcoding values
3. **Error Handling**: Catch and handle `APIException` appropriately
4. **Test Data**: Use builders for creating test data
5. **Assertions**: Use TestNG Assert for consistent assertions
6. **Logging**: Use proper logging for debugging
7. **Cleanup**: Always clean up resources in `@AfterTest`
8. **Documentation**: Add JavaDoc comments to custom methods

---

## Dependencies

Key dependencies used in this framework:

| Dependency | Version | Purpose |
|-----------|---------|---------|
| RestAssured | 5.5.6 | HTTP request building and response validation |
| TestNG | 7.7.0 | Test framework and execution |
| Lombok | 1.18.42 | Reduce boilerplate code |
| Jackson | 2.20.0 | JSON serialization/deserialization |
| WireMock | 3.13.2 | API mocking |
| Allure TestNG | 2.30.0 | Test reporting |
| JsonPath | 2.9.0 | JSON parsing and extraction |

---

## Contributing

1. Create a new branch for your feature
2. Follow the existing code structure
3. Add tests for new functionality
4. Update documentation as needed
5. Submit a pull request

---

## License

[Add your license here]

---

## Support

For issues, questions, or suggestions:
1. Check the Troubleshooting section
2. Review the CODE_REVIEW_REPORT.md
3. Contact the team

---

## Changelog

### Version 0.0.1-SNAPSHOT

- ✅ RestClient with GET, POST, PUT, PATCH, DELETE operations
- ✅ Multiple authentication types
- ✅ Automatic test retry mechanism
- ✅ Configuration management with environment support
- ✅ API mocking with WireMock
- ✅ Exception handling with custom APIException
- ✅ Data models with Lombok
- ✅ Allure test reporting

---

**Last Updated:** May 24, 2026  
**Status:** Active Development
