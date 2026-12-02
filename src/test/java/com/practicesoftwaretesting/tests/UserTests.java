package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.ChangePasswordRequest;
import com.practicesoftwaretesting.models.LoginRequest;
import com.practicesoftwaretesting.models.UserRequest;
import com.practicesoftwaretesting.utils.AuthHelper;
import com.practicesoftwaretesting.utils.TestDataHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all User endpoints (13 endpoints).
 */
public class UserTests extends BaseTest {

    private String userId;
    private String email;
    private String password;
    private String userToken;
    private String refreshedToken;

    @AfterClass(alwaysRun = true)
    public void cleanupUser() {
        if (userId != null) {
            AuthHelper.deleteUserQuietly(userId);
        }
    }

    // 1. POST /users/register
    @Test(priority = 1)
    public void testRegisterUserPositive() {
        String suffix = TestDataHelper.uniqueSuffix();
        email = "user_" + suffix + "@example.com";
        password = "QaUser#" + suffix + "!8X";
        UserRequest req = AuthHelper.buildValidUserRequest(email, password);

        Response response = givenUnauth()
                .body(req)
                .when()
                .post("/users/register")
                .then()
                .statusCode(201)
                .body("email", equalTo(email))
                .extract()
                .response();

        userId = response.jsonPath().getString("id");
        Assert.assertNotNull(userId);
    }

    @Test(priority = 1)
    public void testRegisterUserNegativeWeakPassword() {
        UserRequest req = AuthHelper.buildValidUserRequest(
                "weak_" + TestDataHelper.uniqueSuffix() + "@example.com",
                "123"
        );

        givenUnauth()
                .body(req)
                .when()
                .post("/users/register")
                .then()
                .statusCode(422);
    }

    // 2. POST /users/login
    @Test(priority = 2, dependsOnMethods = "testRegisterUserPositive")
    public void testLoginUserPositive() {
        Response response = givenUnauth()
                .body(new LoginRequest(email, password))
                .when()
                .post("/users/login")
                .then()
                .statusCode(200)
                .body("access_token", not(emptyOrNullString()))
                .extract()
                .response();

        userToken = response.jsonPath().getString("access_token");
        Assert.assertNotNull(userToken);
    }

    @Test(priority = 2, dependsOnMethods = "testRegisterUserPositive")
    public void testLoginUserNegativeWrongPassword() {
        givenUnauth()
                .body(new LoginRequest(email, "WrongPassword!99"))
                .when()
                .post("/users/login")
                .then()
                .statusCode(401);
    }

    // 3. GET /users/me
    @Test(priority = 3, dependsOnMethods = "testLoginUserPositive")
    public void testGetCurrentUserPositive() {
        givenAuth(userToken)
                .when()
                .get("/users/me")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("email", equalTo(email));
    }

    @Test(priority = 3)
    public void testGetCurrentUserNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/users/me")
                .then()
                .statusCode(401);
    }

    // 4. GET /users
    @Test(priority = 4)
    public void testGetAllUsersPositiveAdmin() {
        givenAdmin()
                .queryParam("page", 1)
                .when()
                .get("/users")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThan(0));
    }

    @Test(priority = 4)
    public void testGetAllUsersNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/users")
                .then()
                .statusCode(401);
    }

    // 5. GET /users/search
    @Test(priority = 5, dependsOnMethods = "testRegisterUserPositive")
    public void testSearchUsersPositiveAdmin() {
        givenAdmin()
                .queryParam("q", "Auto")
                .when()
                .get("/users/search")
                .then()
                .statusCode(200)
                .body("data", notNullValue());
    }

    @Test(priority = 5)
    public void testSearchUsersNegativeUnauthorized() {
        givenUnauth()
                .queryParam("q", "Auto")
                .when()
                .get("/users/search")
                .then()
                .statusCode(401);
    }

    @Test(priority = 5)
    public void testQuerySearchUsersPositiveAdmin() {
        givenAdmin()
                .body(Map.of("q", "Auto"))
                .when()
                .request("QUERY", "/users/search")
                .then()
                .statusCode(200)
                .body("data", notNullValue());
    }

    @Test(priority = 5)
    public void testQuerySearchUsersNegativeUnsupportedMediaType() {
        givenAdmin()
                .contentType("text/plain")
                .body("q=Auto")
                .when()
                .request("QUERY", "/users/search")
                .then()
                .statusCode(415);
    }

    // 6. GET /users/{userId}
    @Test(priority = 6, dependsOnMethods = "testRegisterUserPositive")
    public void testGetUserByIdPositive() {
        givenAdmin()
                .when()
                .get("/users/{userId}", userId)
                .then()
                .statusCode(200)
                .body("id", equalTo(userId));
    }

    @Test(priority = 6)
    public void testGetUserByIdNegativeNotFound() {
        givenAdmin()
                .when()
                .get("/users/{userId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 7. PUT /users/{userId}
    @Test(priority = 7, dependsOnMethods = "testLoginUserPositive")
    public void testUpdateUserPositive() {
        UserRequest update = AuthHelper.buildValidUserRequest(email, password);
        update.setFirstName("UpdatedAuto");
        update.setLastName("UpdatedTester");
        update.setPassword(null);

        givenAuth(userToken)
                .body(update)
                .when()
                .put("/users/{userId}", userId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 7)
    public void testUpdateUserNegativeUnauthorized() {
        givenUnauth()
                .body(AuthHelper.buildValidUserRequest("x@example.com", "QaX#12345!"))
                .when()
                .put("/users/{userId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(401);
    }

    // 8. PATCH /users/{userId}
    @Test(priority = 8, dependsOnMethods = "testLoginUserPositive")
    public void testPatchUserPositive() {
        givenAuth(userToken)
                .body(Map.of("first_name", "PatchedAuto"))
                .when()
                .patch("/users/{userId}", userId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 8)
    public void testPatchUserNegativeUnauthorized() {
        givenUnauth()
                .body(Map.of("first_name", "Blocked"))
                .when()
                .patch("/users/{userId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(401);
    }

    // 9. POST /users/change-password
    @Test(priority = 9, dependsOnMethods = "testLoginUserPositive")
    public void testChangePasswordNegativeWrongCurrent() {
        givenAuth(userToken)
                .body(new ChangePasswordRequest("WrongCurrent!1", "NewPass#99!Zx", "NewPass#99!Zx"))
                .when()
                .post("/users/change-password")
                .then()
                .statusCode(anyOf(is(400), is(401), is(422)));
    }

    @Test(priority = 9, dependsOnMethods = "testChangePasswordNegativeWrongCurrent")
    public void testChangePasswordPositive() {
        String newPassword = "QaNew#" + TestDataHelper.uniqueSuffix() + "!9W";
        givenAuth(userToken)
                .body(new ChangePasswordRequest(password, newPassword, newPassword))
                .when()
                .post("/users/change-password")
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        password = newPassword;
        userToken = AuthHelper.login(email, password);
    }

    // 10. POST /users/forgot-password
    @Test(priority = 10, dependsOnMethods = "testChangePasswordPositive")
    public void testForgotPasswordPositive() {
        givenUnauth()
                .body(Map.of("email", email))
                .when()
                .post("/users/forgot-password")
                .then()
                .statusCode(200);
    }

    @Test(priority = 10)
    public void testForgotPasswordNegativeInvalidEmail() {
        givenUnauth()
                .body(Map.of("email", "not-an-email"))
                .when()
                .post("/users/forgot-password")
                .then()
                .statusCode(anyOf(is(400), is(401), is(404), is(422)));
    }

    // 11. GET /users/refresh
    @Test(priority = 11, dependsOnMethods = "testChangePasswordPositive")
    public void testRefreshTokenPositive() {
        Response response = givenAuth(userToken)
                .when()
                .get("/users/refresh")
                .then()
                .statusCode(200)
                .body("access_token", not(emptyOrNullString()))
                .extract()
                .response();

        refreshedToken = response.jsonPath().getString("access_token");
        Assert.assertNotNull(refreshedToken);
    }

    @Test(priority = 11)
    public void testRefreshTokenNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/users/refresh")
                .then()
                .statusCode(anyOf(is(401), is(500)));
    }

    // 12. GET /users/logout
    @Test(priority = 12, dependsOnMethods = "testRefreshTokenPositive")
    public void testLogoutPositive() {
        givenAuth(refreshedToken)
                .when()
                .get("/users/logout")
                .then()
                .statusCode(200);
    }

    @Test(priority = 12)
    public void testLogoutNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/users/logout")
                .then()
                .statusCode(401);
    }

    // 13. DELETE /users/{userId}
    @Test(priority = 13, dependsOnMethods = "testRegisterUserPositive")
    public void testDeleteUserNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/users/{userId}", userId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 14, dependsOnMethods = "testRegisterUserPositive")
    public void testDeleteUserPositiveAdmin() {
        givenAdmin()
                .when()
                .delete("/users/{userId}", userId)
                .then()
                .statusCode(204);

        userId = null;
    }
}
