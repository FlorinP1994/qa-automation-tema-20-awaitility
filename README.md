# HapifyMe API Automation Framework

## Project Overview

This project contains an API automation testing framework for the HapifyMe application.

The framework uses REST Assured and TestNG to automate API tests, including user authentication and the complete user lifecycle.

## Technologies Used

- Java 21
- Maven
- REST Assured 5.5.0
- TestNG 7.10.2
- Jackson Databind 2.18.2
- Awaitility 4.2.2
- GitHub Actions

## Project Structure

```text
qa-automation-tema-20-awaitility/
│
├── .github/
│   └── workflows/
│       └── maven-test.yml
│
├── docs/
│   └── images/
│       └── github-actions-success.jpg
│
├── src/
│   ├── main/
│   └── test/
│       └── java/
│           └── com/
│               └── hapifyme/
│                   └── api/
│                       ├── models/
│                       ├── tests/
│                       └── utils/
│
├── pom.xml
└── README.md
```

## Prerequisites

Make sure the following tools are installed:

- Java JDK 21
- Apache Maven
- Git

## Running Tests Locally

### 1. Clone the repository

```bash
git clone https://github.com/FlorinP1994/qa-automation-tema-20-awaitility.git
cd qa-automation-tema-20-awaitility
```

### 2. Configure environment variables

The login test uses environment variables to read the HapifyMe account credentials.

Credentials must not be stored directly in the source code.

For Git Bash:

```bash
export HAPIFY_USER="your_username"
export HAPIFY_PASS="your_password"
```

Replace the example values with your HapifyMe account credentials.

### 3. Execute the tests

Run the following Maven command:

```bash
mvn clean test
```

Maven will compile the project and execute the TestNG tests.

## Automated Tests

The project currently includes the following automated tests:

### LoginTest

- Reads authentication credentials from environment variables.
- Sends a login request to the HapifyMe API.
- Verifies that a successful login returns HTTP 200.
- Checks that authentication is successful and an authentication token is returned.
- Verifies that login with an incorrect password is rejected.
- Checks that an unsuccessful login does not return an authentication token.

### UserLifecycleTest

Automates the complete user lifecycle:

- Registers a new user with generated test data.
- Waits for the email confirmation token using Awaitility.
- Confirms the user account.
- Logs in with the generated credentials.
- Retrieves the user profile.
- Verifies the user's profile information.
- Updates the profile.
- Verifies that the updated first name and last name are returned.
- Deletes the user profile.
- Verifies that the deleted user can no longer be found.
- Attempts to clean up the test user if the test fails after obtaining an authentication token.

## Continuous Integration – GitHub Actions

The project uses GitHub Actions to automatically execute the Maven test suite.

The workflow is located at:

`.github/workflows/maven-test.yml`

The pipeline is triggered by:

- Pushes to the `main` branch.
- Pull requests targeting the `main` branch.
- Manual workflow execution.

### Pipeline Configuration

The workflow performs the following steps:

1. Checks out the repository.
2. Sets up Java 21.
3. Configures Maven dependency caching.
4. Executes the test suite using Maven.
5. Uploads the Surefire test reports as a GitHub Actions artifact, even if the tests fail.

### GitHub Secrets

Authentication credentials are stored securely in GitHub repository secrets:

- `HAPIFY_USER`
- `HAPIFY_PASS`

These secrets are passed to the Maven test execution as environment variables.

### Latest Successful Pipeline Execution

The latest successful GitHub Actions execution is associated with commit `5bc8876` (run #9).

The workflow completed successfully, and all automated tests passed.

![Latest successful GitHub Actions pipeline](docs/images/github-actions-success.jpg)

The workflow also generated the `test-results` artifact containing the Maven test reports.

## Interesting Test Scenario

The `UserLifecycleTest` implements an end-to-end API testing scenario that verifies the complete lifecycle of a user account.

An interesting behavior was identified during the final verification after account deletion.

When attempting to retrieve the deleted user's profile, the API returns:

- **HTTP status code:** `200 OK`
- **Response status:** `error`
- **Response message:** `User not found.`

Although the response body correctly indicates that the user no longer exists, the HTTP status code is still 200.

From a REST API design perspective, HTTP 404 Not Found would conventionally be expected when requesting a resource that does not exist.

This test documents the API's actual behavior and verifies that the deleted user's profile is no longer available.

## Repository

GitHub repository:

[https://github.com/FlorinP1994/qa-automation-tema-20-awaitility](https://github.com/FlorinP1994/qa-automation-tema-20-awaitility)