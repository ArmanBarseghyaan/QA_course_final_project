package com.practicesoftwaretesting.tests;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Report endpoints (7 endpoints).
 */
public class ReportTests extends BaseTest {

    // 1. GET /reports/total-sales-per-country
    @Test(priority = 1)
    public void testTotalSalesPerCountryPositiveAdmin() {
        givenAdmin()
                .when()
                .get("/reports/total-sales-per-country")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test(priority = 1)
    public void testTotalSalesPerCountryNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/reports/total-sales-per-country")
                .then()
                .statusCode(401);
    }

    @Test(priority = 1)
    public void testTotalSalesPerCountryNegativeCustomerRole() {
        givenCustomer()
                .when()
                .get("/reports/total-sales-per-country")
                .then()
                .statusCode(anyOf(is(401), is(403)));
    }

    // 2. GET /reports/top10-purchased-products
    @Test(priority = 2)
    public void testTop10PurchasedProductsPositiveAdmin() {
        givenAdmin()
                .when()
                .get("/reports/top10-purchased-products")
                .then()
                .statusCode(200)
                .body("size()", lessThanOrEqualTo(10));
    }

    @Test(priority = 2)
    public void testTop10PurchasedProductsNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/reports/top10-purchased-products")
                .then()
                .statusCode(401);
    }

    // 3. GET /reports/top10-best-selling-categories
    @Test(priority = 3)
    public void testTop10BestSellingCategoriesPositiveAdmin() {
        givenAdmin()
                .when()
                .get("/reports/top10-best-selling-categories")
                .then()
                .statusCode(200)
                .body("size()", lessThanOrEqualTo(10));
    }

    @Test(priority = 3)
    public void testTop10BestSellingCategoriesNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/reports/top10-best-selling-categories")
                .then()
                .statusCode(401);
    }

    // 4. GET /reports/total-sales-of-years
    @Test(priority = 4)
    public void testTotalSalesOfYearsPositiveAdmin() {
        givenAdmin()
                .queryParam("years", 2)
                .when()
                .get("/reports/total-sales-of-years")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test(priority = 4)
    public void testTotalSalesOfYearsNegativeUnauthorized() {
        givenUnauth()
                .queryParam("years", 2)
                .when()
                .get("/reports/total-sales-of-years")
                .then()
                .statusCode(401);
    }

    // 5. GET /reports/average-sales-per-month
    @Test(priority = 5)
    public void testAverageSalesPerMonthPositiveAdmin() {
        givenAdmin()
                .queryParam("year", 2026)
                .when()
                .get("/reports/average-sales-per-month")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test(priority = 5)
    public void testAverageSalesPerMonthNegativeUnauthorized() {
        givenUnauth()
                .queryParam("year", 2026)
                .when()
                .get("/reports/average-sales-per-month")
                .then()
                .statusCode(401);
    }

    // 6. GET /reports/average-sales-per-week
    @Test(priority = 6)
    public void testAverageSalesPerWeekPositiveAdmin() {
        givenAdmin()
                .queryParam("year", 2026)
                .when()
                .get("/reports/average-sales-per-week")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test(priority = 6)
    public void testAverageSalesPerWeekNegativeUnauthorized() {
        givenUnauth()
                .queryParam("year", 2026)
                .when()
                .get("/reports/average-sales-per-week")
                .then()
                .statusCode(401);
    }

    // 7. GET /reports/customers-by-country
    @Test(priority = 7)
    public void testCustomersByCountryPositiveAdmin() {
        givenAdmin()
                .when()
                .get("/reports/customers-by-country")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test(priority = 7)
    public void testCustomersByCountryNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/reports/customers-by-country")
                .then()
                .statusCode(401);
    }
}
