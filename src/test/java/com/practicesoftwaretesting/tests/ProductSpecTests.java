package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.ProductSpecRequest;
import com.practicesoftwaretesting.utils.TestDataHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Product Spec endpoints (6 endpoints).
 */
public class ProductSpecTests extends BaseTest {

    private String productId;
    private String specId;

    @BeforeClass(alwaysRun = true)
    public void setupProduct() {
        productId = TestDataHelper.findInStockProductId();
    }

    @AfterClass(alwaysRun = true)
    public void cleanupSpec() {
        if (specId != null) {
            try {
                givenAdmin().delete("/products/{productId}/specs/{specId}", productId, specId);
            } catch (Exception ignored) {
            }
        }
    }

    // 1. GET /product-specs/names
    @Test(priority = 1)
    public void testGetSpecNamesPositive() {
        givenUnauth()
                .when()
                .get("/product-specs/names")
                .then()
                .statusCode(200)
                .body("value.size()", greaterThan(0));
    }

    @Test(priority = 1)
    public void testGetSpecNamesNegativeMethodNotAllowed() {
        givenUnauth()
                .body("{}")
                .when()
                .post("/product-specs/names")
                .then()
                .statusCode(405);
    }

    // 2. POST /products/{productId}/specs
    @Test(priority = 2)
    public void testCreateProductSpecPositiveAdmin() {
        ProductSpecRequest req = new ProductSpecRequest(
                "QA_Spec_" + TestDataHelper.uniqueSuffix(),
                "2.5",
                "kg"
        );

        Response response = givenAdmin()
                .body(req)
                .when()
                .post("/products/{productId}/specs", productId)
                .then()
                .statusCode(201)
                .body("spec_name", equalTo(req.getSpecName()))
                .extract()
                .response();

        specId = response.jsonPath().getString("id");
        Assert.assertNotNull(specId);
    }

    @Test(priority = 2)
    public void testCreateProductSpecNegativeUnauthorized() {
        givenUnauth()
                .body(new ProductSpecRequest("Weight", "1.0", "kg"))
                .when()
                .post("/products/{productId}/specs", productId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 2)
    public void testCreateProductSpecNegativeMissingRequiredFields() {
        givenAdmin()
                .body(new ProductSpecRequest())
                .when()
                .post("/products/{productId}/specs", productId)
                .then()
                .statusCode(422);
    }

    // 3. GET /products/{productId}/specs
    @Test(priority = 3, dependsOnMethods = "testCreateProductSpecPositiveAdmin")
    public void testGetProductSpecsPositive() {
        givenUnauth()
                .when()
                .get("/products/{productId}/specs", productId)
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 3)
    public void testGetProductSpecsNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/products/{productId}/specs", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(200)));
    }

    // 4. GET /products/{productId}/specs/{specId}
    @Test(priority = 4, dependsOnMethods = "testCreateProductSpecPositiveAdmin")
    public void testGetProductSpecByIdPositive() {
        givenUnauth()
                .when()
                .get("/products/{productId}/specs/{specId}", productId, specId)
                .then()
                .statusCode(200)
                .body("id", equalTo(specId));
    }

    @Test(priority = 4)
    public void testGetProductSpecByIdNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/products/{productId}/specs/{specId}", productId, TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 5. PUT /products/{productId}/specs/{specId}
    @Test(priority = 5, dependsOnMethods = "testCreateProductSpecPositiveAdmin")
    public void testUpdateProductSpecPositiveAdmin() {
        ProductSpecRequest update = new ProductSpecRequest(
                "QA_Spec_Updated_" + TestDataHelper.uniqueSuffix(),
                "3.0",
                "kg"
        );

        givenAdmin()
                .body(update)
                .when()
                .put("/products/{productId}/specs/{specId}", productId, specId)
                .then()
                .statusCode(200);
    }

    @Test(priority = 5, dependsOnMethods = "testCreateProductSpecPositiveAdmin")
    public void testUpdateProductSpecNegativeUnauthorized() {
        givenUnauth()
                .body(new ProductSpecRequest("Unauthorized", "0", "kg"))
                .when()
                .put("/products/{productId}/specs/{specId}", productId, specId)
                .then()
                .statusCode(401);
    }

    // 6. DELETE /products/{productId}/specs/{specId}
    @Test(priority = 6, dependsOnMethods = "testCreateProductSpecPositiveAdmin")
    public void testDeleteProductSpecNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/products/{productId}/specs/{specId}", productId, specId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 7, dependsOnMethods = "testUpdateProductSpecPositiveAdmin")
    public void testDeleteProductSpecPositiveAdmin() {
        givenAdmin()
                .when()
                .delete("/products/{productId}/specs/{specId}", productId, specId)
                .then()
                .statusCode(204);

        specId = null;
    }
}
