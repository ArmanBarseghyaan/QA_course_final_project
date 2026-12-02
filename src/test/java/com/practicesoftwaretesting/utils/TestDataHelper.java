package com.practicesoftwaretesting.utils;

import com.practicesoftwaretesting.config.ApiConfig;
import com.practicesoftwaretesting.models.CartItemRequest;
import com.practicesoftwaretesting.models.InvoiceRequest;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Dynamic test-data lookup and builder utilities so tests do not depend on hardcoded IDs.
 */
public final class TestDataHelper {

    public static final String NON_EXISTENT_ID = "00000000000000000000000000";

    private TestDataHelper() {
    }

    public static String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    public static String findAnyBrandId() {
        return RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .when()
                .get("/brands")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("[0].id");
    }

    public static String findAnyCategoryId() {
        return RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .when()
                .get("/categories")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("[0].id");
    }

    public static String findAnyImageId() {
        return RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .when()
                .get("/images")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("[0].id");
    }

    public static String findInStockProductId() {
        for (int page = 1; page <= 5; page++) {
            JsonPath jp = RestAssured.given()
                    .spec(ApiConfig.baseSpec())
                    .queryParam("page", page)
                    .when()
                    .get("/products")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath();

            List<Map<String, Object>> products = jp.getList("data");
            if (products == null || products.isEmpty()) {
                break;
            }
            for (Map<String, Object> product : products) {
                Object inStock = product.get("in_stock");
                Object isRental = product.get("is_rental");
                if (Boolean.TRUE.equals(inStock) && !Boolean.TRUE.equals(isRental)) {
                    return String.valueOf(product.get("id"));
                }
            }
        }
        throw new IllegalStateException("No in-stock non-rental product found in catalog");
    }

    public static String createCartWithInStockItem() {
        String cartId = RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .body("{}")
                .when()
                .post("/carts")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getString("id");

        String productId = findInStockProductId();
        RestAssured.given()
                .spec(ApiConfig.baseSpec())
                .body(new CartItemRequest(productId, 1))
                .when()
                .post("/carts/{id}", cartId)
                .then()
                .statusCode(200);

        return cartId;
    }

    public static InvoiceRequest buildValidInvoiceRequest(String cartId) {
        InvoiceRequest request = new InvoiceRequest();
        request.setBillingStreet("Lesingel 12");
        request.setBillingCity("Steensel");
        request.setBillingState("Noord-Holland");
        request.setBillingCountry("NL");
        request.setBillingPostalCode("1012AB");
        request.setPaymentMethod("cash-on-delivery");
        request.setPaymentDetails(Collections.emptyMap());
        request.setCartId(cartId);
        return request;
    }
}
