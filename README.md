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
- Verifies that the response status code is HTTP 200.
- Verifies that authentication is successful.
- Checks that an authentication token is returned.

### UserLifecycleTest

Automates the complete user lifecycle:

- Registers a new user with generated test data.
- Waits for the email confirmation token.
- Confirms the user account.
- Logs in with the generated credentials.
- Retrieves the user profile.
- Updates the profile.
- Deletes the user profile.
- Verifies that the deleted user can no longer be found.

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
5. Uploads the Surefire test reports as a GitHub Actions artifact.

### GitHub Secrets

Authentication credentials are stored securely in GitHub repository secrets:

- `HAPIFY_USER`
- `HAPIFY_PASS`

These secrets are passed to the Maven test execution as environment variables.

### Successful Pipeline Execution

The latest successful GitHub Actions execution is associated with commit `46e55f2`.

![GitHub Actions successful pipeline](docs/images/github-actions-success.jpg)

The workflow completed successfully and generated the `test-results` artifact containing the Maven test reports.

## Interesting Test Scenario

The `UserLifecycleTest` implements an end-to-end API testing scenario that verifies the complete lifecycle of a user account.

An important part of this test is the final verification after account deletion. The test confirms that attempting to retrieve the deleted user's profile returns an error with the message:

`User not found.`

This verifies that the deletion operation is reflected correctly by the API.

## Repository

GitHub repository:


[https://github.com/FlorinP1994/qa-automation-tema-20-awaitility](https://github.com/FlorinP1994/qa-automation-tema-20-awaitility)