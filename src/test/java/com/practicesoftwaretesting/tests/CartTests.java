package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.CartItemRequest;
import com.practicesoftwaretesting.utils.TestDataHelper;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Cart endpoints (6 endpoints).
 */
public class CartTests extends BaseTest {

    private final List<String> createdCartIds = new ArrayList<>();
    private String cartId;
    private String inStockProductId;

    @AfterClass(alwaysRun = true)
    public void cleanupCarts() {
        for (String id : createdCartIds) {
            try {
                givenUnauth().delete("/carts/{cartId}", id);
            } catch (Exception ignored) {
            }
        }
    }

    // 1. POST /carts
    @Test(priority = 1)
    public void testCreateCartPositive() {
        cartId = givenUnauth()
                .body("{}")
                .when()
                .post("/carts")
                .then()
                .statusCode(201)
                .body("id", not(emptyOrNullString()))
                .extract()
                .jsonPath()
                .getString("id");

        Assert.assertNotNull(cartId);
        createdCartIds.add(cartId);
    }

    @Test(priority = 1)
    public void testCreateCartNegativeMethodNotAllowed() {
        givenUnauth()
                .when()
                .get("/carts")
                .then()
                .statusCode(405);
    }

    // 2. POST /carts/{id}
    @Test(priority = 2, dependsOnMethods = "testCreateCartPositive")
    public void testAddItemToCartPositive() {
        inStockProductId = TestDataHelper.findInStockProductId();

        givenUnauth()
                .body(new CartItemRequest(inStockProductId, 1))
                .when()
                .post("/carts/{id}", cartId)
                .then()
                .statusCode(200)
                .body("result", not(emptyOrNullString()));
    }

    @Test(priority = 2, dependsOnMethods = "testCreateCartPositive")
    public void testAddItemToCartNegativeNonExistentProduct() {
        givenUnauth()
                .body(new CartItemRequest(TestDataHelper.NON_EXISTENT_ID, 1))
                .when()
                .post("/carts/{id}", cartId)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 3. GET /carts/{cartId}
    @Test(priority = 3, dependsOnMethods = "testAddItemToCartPositive")
    public void testGetCartPositive() {
        givenUnauth()
                .when()
                .get("/carts/{cartId}", cartId)
                .then()
                .statusCode(200)
                .body("id", equalTo(cartId))
                .body("cart_items.size()", greaterThanOrEqualTo(1))
                .body("cart_items.product_id", hasItem(inStockProductId));
    }

    @Test(priority = 3)
    public void testGetCartNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/carts/{cartId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 4. PUT /carts/{cartId}/product/quantity
    @Test(priority = 4, dependsOnMethods = "testAddItemToCartPositive")
    public void testUpdateCartQuantityPositive() {
        givenUnauth()
                .body(new CartItemRequest(inStockProductId, 3))
                .when()
                .put("/carts/{cartId}/product/quantity", cartId)
                .then()
                .statusCode(200);

        givenUnauth()
                .when()
                .get("/carts/{cartId}", cartId)
                .then()
                .statusCode(200)
                .body("cart_items.find { it.product_id == '" + inStockProductId + "' }.quantity", equalTo(3));
    }

    @Test(priority = 4, dependsOnMethods = "testAddItemToCartPositive")
    public void testUpdateCartQuantityNegativeInvalidQuantity() {
        givenUnauth()
                .body(new CartItemRequest(inStockProductId, 0))
                .when()
                .put("/carts/{cartId}/product/quantity", cartId)
                .then()
                .statusCode(422);
    }

    // 5. DELETE /carts/{cartId}/product/{productId}
    @Test(priority = 5, dependsOnMethods = "testUpdateCartQuantityPositive")
    public void testDeleteProductFromCartPositive() {
        givenUnauth()
                .when()
                .delete("/carts/{cartId}/product/{productId}", cartId, inStockProductId)
                .then()
                .statusCode(204);
    }

    @Test(priority = 5, dependsOnMethods = "testCreateCartPositive")
    public void testDeleteProductFromCartNegativeNotFound() {
        givenUnauth()
                .when()
                .delete("/carts/{cartId}/product/{productId}", cartId, TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(204);
    }

    // 6. DELETE /carts/{cartId}
    @Test(priority = 6, dependsOnMethods = "testDeleteProductFromCartPositive")
    public void testDeleteCartPositive() {
        givenUnauth()
                .when()
                .delete("/carts/{cartId}", cartId)
                .then()
                .statusCode(204);

        createdCartIds.remove(cartId);
    }

    @Test(priority = 6)
    public void testDeleteCartNegativeNotFound() {
        givenUnauth()
                .when()
                .delete("/carts/{cartId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }
}
