package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.utils.AuthHelper;
import com.practicesoftwaretesting.utils.TotpHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all TOTP endpoints (2 endpoints).
 */
public class TotpTests extends BaseTest {

    private AuthHelper.RegisteredUser user;
    private String totpSecret;

    @BeforeClass(alwaysRun = true)
    public void setupUser() {
        user = AuthHelper.registerAndLoginFreshUser();
    }

    @AfterClass(alwaysRun = true)
    public void cleanupUser() {
        if (user != null) {
            AuthHelper.deleteUserQuietly(user.id());
        }
    }

    // 1. POST /totp/setup
    @Test(priority = 1)
    public void testSetupTotpPositive() {
        Response response = givenAuth(user.token())
                .body("{}")
                .when()
                .post("/totp/setup")
                .then()
                .statusCode(200)
                .body("secret", not(emptyOrNullString()))
                .body("qrCodeUrl", containsString("otpauth://totp/"))
                .extract()
                .response();

        totpSecret = response.jsonPath().getString("secret");
        Assert.assertNotNull(totpSecret);
    }

    @Test(priority = 1)
    public void testSetupTotpNegativeUnauthorized() {
        givenUnauth()
                .body("{}")
                .when()
                .post("/totp/setup")
                .then()
                .statusCode(401);
    }

    // 2. POST /totp/verify
    @Test(priority = 2, dependsOnMethods = "testSetupTotpPositive")
    public void testVerifyTotpNegativeInvalidCode() {
        givenAuth(user.token())
                .body(Map.of(
                        "access_token", user.token(),
                        "totp", "000000"
                ))
                .when()
                .post("/totp/verify")
                .then()
                .statusCode(anyOf(is(400), is(422)));
    }

    @Test(priority = 2)
    public void testVerifyTotpNegativeUnauthorized() {
        givenUnauth()
                .body(Map.of(
                        "access_token", "invalid-token",
                        "totp", "123456"
                ))
                .when()
                .post("/totp/verify")
                .then()
                .statusCode(401);
    }

    @Test(priority = 3, dependsOnMethods = "testSetupTotpPositive")
    public void testVerifyTotpPositive() {
        String validCode = TotpHelper.generateCode(totpSecret);

        givenAuth(user.token())
                .body(Map.of(
                        "access_token", user.token(),
                        "totp", validCode
                ))
                .when()
                .post("/totp/verify")
                .then()
                .statusCode(200);
    }
}
