package com.practicesoftwaretesting.tests;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for Image endpoints (1 endpoint).
 */
public class ImageTests extends BaseTest {

    // 1. GET /images
    @Test(priority = 1)
    public void testGetAllImagesPositive() {
        givenUnauth()
                .when()
                .get("/images")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].id", not(emptyOrNullString()))
                .body("[0].file_name", not(emptyOrNullString()));
    }

    @Test(priority = 1)
    public void testGetAllImagesNegativeMethodNotAllowed() {
        givenUnauth()
                .body("{}")
                .when()
                .post("/images")
                .then()
                .statusCode(405);
    }
}
