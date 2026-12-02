package com.practicesoftwaretesting.utils;

import com.practicesoftwaretesting.config.ApiConfig;
import com.practicesoftwaretesting.models.Address;
import com.practicesoftwaretesting.models.LoginRequest;
import com.practicesoftwaretesting.models.UserRequest;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.UUID;

/**
 * Helper for obtaining JWT tokens and managing disposable test users.
 */
public final class AuthHelper {

    private static volatile String adminToken;
    private static volatile String customerToken;

    public record RegisteredUser(String id, String email, String password, String token) {
    }

    private AuthHelper() {
    }

    public static String login(String email, String password) {
        Response response = RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .body(new LoginRequest(email, password))
                .when()
                .post("/users/login")
                .then()
                .statusCode(200)
                .extract()
                .response();
        return response.jsonPath().getString("access_token");
    }

    public static String getAdminToken() {
        if (adminToken == null) {
            synchronized (AuthHelper.class) {
                if (adminToken == null) {
                    adminToken = login(ApiConfig.ADMIN_EMAIL, ApiConfig.ADMIN_PASSWORD);
                }
            }
        }
        return adminToken;
    }

    public static String getCustomerToken() {
        if (customerToken == null) {
            synchronized (AuthHelper.class) {
                if (customerToken == null) {
                    customerToken = login(ApiConfig.CUSTOMER_EMAIL, ApiConfig.CUSTOMER_PASSWORD);
                }
            }
        }
        return customerToken;
    }

    public static RegisteredUser registerAndLoginFreshUser() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String email = "qa_" + suffix + "@example.com";
        String password = "Qa#" + suffix + "!9Z";

        UserRequest request = buildValidUserRequest(email, password);
        String userId = RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .body(request)
                .when()
                .post("/users/register")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getString("id");

        String token = login(email, password);
        return new RegisteredUser(userId, email, password, token);
    }

    public static UserRequest buildValidUserRequest(String email, String password) {
        UserRequest user = new UserRequest();
        user.setFirstName("Auto");
        user.setLastName("Tester");
        user.setEmail(email);
        user.setPassword(password);
        user.setDob("1992-04-15");
        user.setPhone("0612345678");
        user.setAddress(new Address(
                "Lesingel",
                "12",
                "Steensel",
                "Noord-Holland",
                "NL",
                "1012AB"
        ));
        return user;
    }

    public static void deleteUserQuietly(String userId) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        try {
            RestAssured.given()
                    .spec(ApiConfig.authSpec(getAdminToken()))
                    .when()
                    .delete("/users/{userId}", userId);
        } catch (Exception ignored) {
        }
    }
}
