package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Positive and negative TestNG tests for Stream endpoint (1 endpoint).
 */
public class StreamTests extends BaseTest {

    // 1. GET /sales-stream
    @Test(priority = 1)
    public void testSalesStreamPositive() {
        Response response = RestAssured.given()
                .baseUri(ApiConfig.BASE_URL)
                .accept("text/event-stream")
                .queryParam("limit", 2)
                .queryParam("interval", 50)
                .queryParam("seed", 42)
                .when()
                .get("/sales-stream")
                .then()
                .statusCode(200)
                .contentType("text/event-stream")
                .extract()
                .response();

        String body = response.asString();
        Assert.assertTrue(body.contains("event: open"), "SSE stream should include open event");
        Assert.assertTrue(body.contains("event: sale"), "SSE stream should include sale event");
        Assert.assertTrue(body.contains("event: end"), "SSE stream should include end event");
    }

    @Test(priority = 1)
    public void testSalesStreamNegativeMethodNotAllowed() {
        givenUnauth()
                .body("{}")
                .when()
                .post("/sales-stream")
                .then()
                .statusCode(405);
    }
}
