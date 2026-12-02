package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.ProductRequest;
import com.practicesoftwaretesting.utils.TestDataHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Product endpoints (8 endpoints).
 */
public class ProductTests extends BaseTest {

    private final List<String> createdProductIds = new ArrayList<>();
    private String productId;
    private String productName;

    @AfterClass(alwaysRun = true)
    public void cleanupProducts() {
        for (String id : createdProductIds) {
            try {
                givenAdmin().delete("/products/{productId}", id);
            } catch (Exception ignored) {
            }
        }
    }

    // 1. GET /products
    @Test(priority = 1)
    public void testGetAllProductsPositive() {
        givenUnauth()
                .queryParam("page", 1)
                .when()
                .get("/products")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThan(0))
                .body("current_page", equalTo(1));
    }

    @Test(priority = 1)
    public void testGetAllProductsNegativeMethodNotAllowed() {
        givenUnauth()
                .when()
                .delete("/products")
                .then()
                .statusCode(405);
    }

    // 2. POST /products
    @Test(priority = 2)
    public void testCreateProductPositive() {
        productName = "TestTool_" + TestDataHelper.uniqueSuffix();
        ProductRequest request = new ProductRequest();
        request.setName(productName);
        request.setDescription("Automated test tool description");
        request.setPrice(29.99);
        request.setCategoryId(TestDataHelper.findAnyCategoryId());
        request.setBrandId(TestDataHelper.findAnyBrandId());
        request.setProductImageId(TestDataHelper.findAnyImageId());
        request.setIsLocationOffer(false);
        request.setIsRental(false);
        request.setCo2Rating("A");

        Response response = givenUnauth()
                .body(request)
                .when()
                .post("/products")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("name", equalTo(productName))
                .extract()
                .response();

        productId = response.jsonPath().getString("id");
        Assert.assertNotNull(productId);
        createdProductIds.add(productId);
    }

    @Test(priority = 2)
    public void testCreateProductNegativeMissingRequiredFields() {
        givenUnauth()
                .body(new ProductRequest())
                .when()
                .post("/products")
                .then()
                .statusCode(422);
    }

    // 3. GET /products/{productId}
    @Test(priority = 3, dependsOnMethods = "testCreateProductPositive")
    public void testGetProductByIdPositive() {
        givenUnauth()
                .when()
                .get("/products/{productId}", productId)
                .then()
                .statusCode(200)
                .body("id", equalTo(productId))
                .body("name", equalTo(productName));
    }

    @Test(priority = 3)
    public void testGetProductByIdNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/products/{productId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 4. PUT /products/{productId}
    @Test(priority = 4, dependsOnMethods = "testCreateProductPositive")
    public void testUpdateProductPositive() {
        productName = "UpdatedTool_" + TestDataHelper.uniqueSuffix();
        ProductRequest request = new ProductRequest();
        request.setName(productName);
        request.setDescription("Updated description");
        request.setPrice(49.50);
        request.setCategoryId(TestDataHelper.findAnyCategoryId());
        request.setBrandId(TestDataHelper.findAnyBrandId());
        request.setProductImageId(TestDataHelper.findAnyImageId());
        request.setIsLocationOffer(true);
        request.setIsRental(false);
        request.setCo2Rating("B");

        givenUnauth()
                .body(request)
                .when()
                .put("/products/{productId}", productId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 4)
    public void testUpdateProductNegativeNotFound() {
        givenUnauth()
                .body(new ProductRequest())
                .when()
                .put("/products/{productId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 5. PATCH /products/{productId}
    @Test(priority = 5, dependsOnMethods = "testCreateProductPositive")
    public void testPatchProductPositive() {
        productName = "PatchedTool_" + TestDataHelper.uniqueSuffix();
        ProductRequest patch = new ProductRequest();
        patch.setName(productName);

        givenUnauth()
                .body(patch)
                .when()
                .patch("/products/{productId}", productId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 5)
    public void testPatchProductNegativeNotFound() {
        ProductRequest patch = new ProductRequest();
        patch.setName("GhostProduct");

        givenUnauth()
                .body(patch)
                .when()
                .patch("/products/{productId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 6. GET /products/{productId}/related
    @Test(priority = 6)
    public void testGetRelatedProductsPositive() {
        String existingId = TestDataHelper.findInStockProductId();
        givenUnauth()
                .when()
                .get("/products/{productId}/related", existingId)
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test(priority = 6)
    public void testGetRelatedProductsNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/products/{productId}/related", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(500)));
    }

    // 7. GET /products/search
    @Test(priority = 7, dependsOnMethods = "testPatchProductPositive")
    public void testSearchProductsPositive() {
        givenUnauth()
                .queryParam("q", "Hammer")
                .when()
                .get("/products/search")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 7)
    public void testSearchProductsNegativeNoMatch() {
        givenUnauth()
                .queryParam("q", "NonExistentProduct_" + TestDataHelper.uniqueSuffix())
                .when()
                .get("/products/search")
                .then()
                .statusCode(200)
                .body("data.size()", equalTo(0));
    }

    @Test(priority = 7)
    public void testQuerySearchProductsPositive() {
        givenUnauth()
                .body(Map.of("q", "Hammer"))
                .when()
                .request("QUERY", "/products/search")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 7)
    public void testQuerySearchProductsNegativeUnsupportedMediaType() {
        givenUnauth()
                .contentType("text/plain")
                .body("q=Hammer")
                .when()
                .request("QUERY", "/products/search")
                .then()
                .statusCode(415);
    }

    // 8. DELETE /products/{productId}
    @Test(priority = 8, dependsOnMethods = "testCreateProductPositive")
    public void testDeleteProductNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/products/{productId}", productId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 9, dependsOnMethods = "testCreateProductPositive")
    public void testDeleteProductPositiveAdmin() {
        givenAdmin()
                .when()
                .delete("/products/{productId}", productId)
                .then()
                .statusCode(204);

        createdProductIds.remove(productId);
    }
}
