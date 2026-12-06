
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

        // Display response status without exposing the token
        System.out.println(
                "LOGIN STATUS: " + loginResponse.statusCode()
        );

        // Verify successful authentication
        assertEquals(
                loginResponse.statusCode(),
                200,
                "Login request failed"
        );

        // Deserialize response
        UserResponse loggedInUser =
                loginResponse.as(UserResponse.class);

        // Verify authentication
        assertEquals(loggedInUser.getStatus(), "success");
        assertNotNull(loggedInUser.getToken());
    }
}
