
package com.hapifyme.api.utils;

import io.restassured.response.Response;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ApiPoller {

    private ApiPoller() {
    }

    public static String waitForConfirmationToken(
            String baseUrl,
            String apiKey,
            String email) {

        AtomicReference<String> confirmationToken =
                new AtomicReference<>();

        await()
                .alias("Asteptare token confirmare email")
                .atMost(30, TimeUnit.SECONDS)
                .pollInterval(2, TimeUnit.SECONDS)
                .untilAsserted(() -> {

                    Response response = given()
                            .baseUri(baseUrl)
                            .header("Authorization", apiKey)
                            .queryParam("username_or_email", email)
                            .when()
                            .get("/user/retrieve_token.php");

                    response.then()
                            .statusCode(200)
                            .body("status", equalTo("success"))
                            .body("confirmation_token", notNullValue());

                    confirmationToken.set(
                            response.jsonPath()
                                    .getString("confirmation_token")
                    );
                });

        return confirmationToken.get();
    }
}
