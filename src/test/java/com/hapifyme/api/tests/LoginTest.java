
package com.hapifyme.api.tests;

import com.hapifyme.api.models.LoginRequest;
import com.hapifyme.api.models.UserResponse;
import com.hapifyme.api.utils.ApiConfig;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class LoginTest {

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
                        .baseUri(ApiConfig.BASE_URL)
                        .contentType("application/json")
                        .body(loginRequest)
                        .when()
                        .post("/user/login.php")
                        .then()
                        .extract()
                        .response();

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

    @Test
    public void loginWithWrongPasswordIsRejected() {

        // Read username from environment variables
        String username = System.getenv("HAPIFY_USER");

        // Verify that username is configured
        assertTrue(
                username != null && !username.isBlank(),
                "HAPIFY_USER environment variable is not configured"
        );

        // Send login request with an incorrect password
        Response response =
                given()
                        .baseUri(ApiConfig.BASE_URL)
                        .contentType("application/json")
                        .body(
                                new LoginRequest(
                                        username,
                                        "WrongPass_" + System.nanoTime()
                                )
                        )
                        .when()
                        .post("/user/login.php");

        // Verify that authentication is rejected
        assertEquals(
                response.statusCode(),
                401,
                "Login with an incorrect password should return HTTP 401"
        );

        // Deserialize response
        UserResponse body = response.as(UserResponse.class);

        // Verify error response
        assertEquals(body.getStatus(), "error");
        assertNull(
                body.getToken(),
                "A token should not be returned for an incorrect password"
        );
    }
}
