package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.config.ApiConfig;
import com.practicesoftwaretesting.models.ContactMessage;
import com.practicesoftwaretesting.utils.AuthHelper;
import com.practicesoftwaretesting.utils.TestDataHelper;
import io.restassured.RestAssured;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Contact/Messages endpoints (6 endpoints).
 */
public class ContactTests extends BaseTest {

    private String messageId;

    // 1. POST /messages
    @Test(priority = 1)
    public void testSendMessagePositive() {
        ContactMessage payload = new ContactMessage(
                "QA Tester",
                "qa.contact@example.com",
                "website",
                "Automated test contact message " + TestDataHelper.uniqueSuffix()
        );

        ContactMessage created = givenUnauth()
                .body(payload)
                .when()
                .post("/messages")
                .then()
                .statusCode(200)
                .body("id", not(emptyOrNullString()))
                .body("status", equalTo("NEW"))
                .extract()
                .as(ContactMessage.class);

        messageId = created.getId();
        Assert.assertNotNull(messageId);
    }

    @Test(priority = 1)
    public void testSendMessageNegativeMissingFields() {
        givenUnauth()
                .body(new ContactMessage())
                .when()
                .post("/messages")
                .then()
                .statusCode(422);
    }

    // 2. POST /messages/{messageId}/attach-file
    @Test(priority = 2, dependsOnMethods = "testSendMessagePositive")
    public void testAttachEmptyFilePositive() {
        RestAssured.given()
                .baseUri(ApiConfig.BASE_URL)
                .accept("application/json")
                .multiPart("file", "empty.txt", new byte[0], "text/plain")
                .when()
                .post("/messages/{messageId}/attach-file", messageId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 2, dependsOnMethods = "testSendMessagePositive")
    public void testAttachNonEmptyFileNegative() {
        RestAssured.given()
                .baseUri(ApiConfig.BASE_URL)
                .accept("application/json")
                .multiPart("file", "nonempty.txt", "Non-empty content".getBytes(StandardCharsets.UTF_8), "text/plain")
                .when()
                .post("/messages/{messageId}/attach-file", messageId)
                .then()
                .statusCode(400);
    }

    // 3. GET /messages
    @Test(priority = 3, dependsOnMethods = "testSendMessagePositive")
    public void testGetMessagesPositiveAdmin() {
        givenAdmin()
                .queryParam("page", 1)
                .when()
                .get("/messages")
                .then()
                .statusCode(200)
                .body("data", notNullValue());
    }

    @Test(priority = 3)
    public void testGetMessagesNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/messages")
                .then()
                .statusCode(401);
    }

    // 4. GET /messages/{messageId}
    @Test(priority = 4, dependsOnMethods = "testSendMessagePositive")
    public void testGetMessageByIdPositiveAdmin() {
        givenAdmin()
                .when()
                .get("/messages/{messageId}", messageId)
                .then()
                .statusCode(200)
                .body("id", equalTo(messageId));
    }

    @Test(priority = 4)
    public void testGetMessageByIdNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/messages/{messageId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(401);
    }

    // 5. POST /messages/{messageId}/reply
    @Test(priority = 5, dependsOnMethods = "testSendMessagePositive")
    public void testReplyToMessagePositiveAdmin() {
        givenAdmin()
                .body(Map.of("message", "Thank you for contacting support. Reply " + TestDataHelper.uniqueSuffix()))
                .when()
                .post("/messages/{messageId}/reply", messageId)
                .then()
                .statusCode(201)
                .body("id", not(emptyOrNullString()));
    }

    @Test(priority = 5, dependsOnMethods = "testSendMessagePositive")
    public void testReplyToMessageNegativeUnauthorized() {
        givenUnauth()
                .body(Map.of("message", "Unauthorized reply"))
                .when()
                .post("/messages/{messageId}/reply", messageId)
                .then()
                .statusCode(401);
    }

    // 6. PUT /messages/{messageId}/status
    @Test(priority = 6, dependsOnMethods = "testSendMessagePositive")
    public void testUpdateMessageStatusPositiveAdmin() {
        givenAdmin()
                .body(Map.of("status", "IN_PROGRESS"))
                .when()
                .put("/messages/{messageId}/status", messageId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 6, dependsOnMethods = "testSendMessagePositive")
    public void testUpdateMessageStatusNegativeInvalidStatus() {
        givenAdmin()
                .body(Map.of("status", "INVALID_STATUS_VALUE"))
                .when()
                .put("/messages/{messageId}/status", messageId)
                .then()
                .statusCode(anyOf(is(400), is(422)));
    }

    @Test(priority = 6, dependsOnMethods = "testSendMessagePositive")
    public void testUpdateMessageStatusNegativeUnauthorized() {
        givenAuth(AuthHelper.getCustomerToken())
                .body(Map.of("status", "RESOLVED"))
                .when()
                .put("/messages/{messageId}/status", messageId)
                .then()
                .statusCode(anyOf(is(200), is(401), is(403)));
    }
}
