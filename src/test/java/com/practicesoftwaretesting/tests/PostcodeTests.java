package com.practicesoftwaretesting.tests;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for Postcode endpoint (1 endpoint).
 */
public class PostcodeTests extends BaseTest {

    // 1. GET /postcode-lookup
    @Test(priority = 1)
    public void testPostcodeLookupPositive() {
        givenUnauth()
                .queryParam("country", "NL")
                .queryParam("postcode", "1012AB")
                .when()
                .get("/postcode-lookup")
                .then()
                .statusCode(200)
                .body("country", equalTo("NL"))
                .body("postcode", equalTo("1012AB"))
                .body("street", not(emptyOrNullString()))
                .body("city", not(emptyOrNullString()));
    }

    @Test(priority = 1)
    public void testPostcodeLookupNegativeMissingRequiredParams() {
        givenUnauth()
                .queryParam("country", "NL")
                .when()
                .get("/postcode-lookup")
                .then()
                .statusCode(422);
    }
}
