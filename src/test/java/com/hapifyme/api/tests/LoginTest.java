
package com.hapifyme.api.tests;

import com.hapifyme.api.models.LoginRequest;
import com.hapifyme.api.models.UserResponse;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class LoginTest {

    private static final String BASE_URL =
            "https://apps.qualiadept.eu/hapifyme/api";

    @Test
    public void loginWithEnvironmentCredentials() {

        // Read credentials from environment variables
        String username = System.getenv("HAPIFY_USER");
        String password = System.getenv("HAPIFY_PASS");

        // Verify that both environment variables are configured
        assertTrue(
                username != null && !username.isBlank(),
                "HAPIFY_USER environment variable is not configured"
        );

        assertTrue(
                password != null && !password.isBlank(),
                "HAPIFY_PASS environment variable is not configured"
        );

        // Create login request
        LoginRequest loginRequest =
                new LoginRequest(username, password);

        // Send login request
        Response loginResponse =
                given()
                        .baseUri(BASE_URL)
                        .contentType("application/json")
                        .body(loginRequest)
                        .when()
                        .post("/user/login.php")
                        .then()
                        .extract()
                        .response();

        // Display response information for diagnosis
        System.out.println(
                "LOGIN STATUS: " + loginResponse.statusCode()
        );

        System.out.println(
                "LOGIN CONTENT TYPE: " + loginResponse.getContentType()
        );

        String responseBody = loginResponse.asString();

        System.out.println(
                "LOGIN RESPONSE BODY PREVIEW: "
                        + responseBody.substring(
                        0,
                        Math.min(500, responseBody.length())
                )
        );

        // Verify successful HTTP response
        assertEquals(loginResponse.statusCode(), 200);

        // Verify JSON response
        assertTrue(
                loginResponse.getContentType().contains("application/json"),
                "Login response is not JSON"
        );

        // Deserialize response
        UserResponse loggedInUser =
                loginResponse.as(UserResponse.class);

        // Verify successful authentication
        assertEquals(loggedInUser.getStatus(), "success");
        assertNotNull(loggedInUser.getToken());
    }
}
