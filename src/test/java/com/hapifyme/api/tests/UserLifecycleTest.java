
package com.hapifyme.api.tests;

import com.hapifyme.api.models.LoginRequest;
import com.hapifyme.api.models.ProfileRequest;
import com.hapifyme.api.models.RegisterRequest;
import com.hapifyme.api.models.UserResponse;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;

import io.restassured.response.Response;

import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class UserLifecycleTest {

    private static final String BASE_URL =
            "https://apps.qualiadept.eu/hapifyme/api";

    @Test
    public void completeUserLifecycleTest() {

        // 1. REGISTER USER

        String email = DataGenerator.uniqueEmail();
        String firstName = DataGenerator.firstName();
        String lastName = DataGenerator.lastName();
        String password = DataGenerator.password();

        RegisterRequest registerRequest =
                new RegisterRequest(firstName, lastName, email, password);

        Response registerResponse =
                given()
                        .baseUri(BASE_URL)
                        .contentType("application/json")
                        .body(registerRequest)
                        .when()
                        .post("/user/register.php")
                        .then()
                        .statusCode(201)
                        .extract()
                        .response();

        UserResponse registeredUser =
                registerResponse.as(UserResponse.class);

        assertEquals(registeredUser.getStatus(), "success");
        assertNotNull(registeredUser.getApiKey());
        assertNotNull(registeredUser.getUserId());

        String apiKey = registeredUser.getApiKey();
        String userId = registeredUser.getUserId();
        String username = registeredUser.getUsername();

        // 2. WAIT FOR CONFIRMATION TOKEN

        String confirmationToken =
                ApiPoller.waitForConfirmationToken(BASE_URL, apiKey, email);

        assertNotNull(confirmationToken);

        // 3. CONFIRM EMAIL

        given()
                .baseUri(BASE_URL)
                .queryParam("token", confirmationToken)
                .when()
                .get("/user/confirm_email.php")
                .then()
                .statusCode(200)
                .body("status",
                        org.hamcrest.Matchers.equalTo("success"));

        // 4. LOGIN

        LoginRequest loginRequest =
                new LoginRequest(username, password);

        Response loginResponse =
                given()
                        .baseUri(BASE_URL)
                        .contentType("application/json")
                        .body(loginRequest)
                        .when()
                        .post("/user/login.php")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        UserResponse loggedInUser =
                loginResponse.as(UserResponse.class);

        assertNotNull(loggedInUser.getToken());

        String bearerToken = loggedInUser.getToken();

        // 5. READ PROFILE

        Response profileResponse =
                given()
                        .baseUri(BASE_URL)
                        .header("Authorization", apiKey)
                        .queryParam("user_id", userId)
                        .when()
                        .get("/user/get_profile.php")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        System.out.println("PROFILE RESPONSE:");
        System.out.println(profileResponse.asPrettyString());

        assertEquals(
                profileResponse.jsonPath().getString("user.email"),
                email
        );

        assertEquals(
                profileResponse.jsonPath().getString("user.first_name"),
                firstName
        );

        // 6. UPDATE PROFILE

        String updatedFirstName = DataGenerator.updatedFirstName();
        String updatedLastName = DataGenerator.updatedLastName();

        ProfileRequest profileRequest =
                new ProfileRequest(
                        userId,
                        updatedFirstName,
                        updatedLastName,
                        email,
                        ""
                );

        given()
                .baseUri(BASE_URL)
                .header("Authorization", apiKey)
                .contentType("application/json")
                .body(profileRequest)
                .when()
                .put("/user/update_profile.php")
                .then()
                .statusCode(200);

        // VERIFY UPDATED PROFILE

        Response updatedProfileResponse =
                given()
                        .baseUri(BASE_URL)
                        .header("Authorization", apiKey)
                        .queryParam("user_id", userId)
                        .when()
                        .get("/user/get_profile.php")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        assertEquals(
                updatedProfileResponse.jsonPath().getString("user.first_name"),
                updatedFirstName
        );

        // 7. DELETE PROFILE

        given()
                .baseUri(BASE_URL)
                .auth()
                .oauth2(bearerToken)
                .when()
                .delete("/user/delete_profile.php")
                .then()
                .statusCode(200);

        // 8. VERIFY THAT USER NO LONGER EXISTS

        Response deletedUserResponse =
                given()
                        .baseUri(BASE_URL)
                        .header("Authorization", apiKey)
                        .queryParam("user_id", userId)
                        .when()
                        .get("/user/get_profile.php")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        assertEquals(
                deletedUserResponse.jsonPath().getString("status"),
                "error"
        );

        assertEquals(
                deletedUserResponse.jsonPath().getString("message"),
                "User not found."
        );
    }
}
