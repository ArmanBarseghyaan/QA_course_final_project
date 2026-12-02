package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.Brand;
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
 * Positive and negative TestNG tests for all Brand endpoints (7 endpoints).
 */
public class BrandTests extends BaseTest {

    private final List<String> createdBrandIds = new ArrayList<>();
    private String brandId;
    private String brandName;
    private String brandSlug;

    @AfterClass(alwaysRun = true)
    public void cleanupBrands() {
        for (String id : createdBrandIds) {
            try {
                givenAdmin().delete("/brands/{brandId}", id);
            } catch (Exception ignored) {
            }
        }
    }

    // 1. GET /brands
    @Test(priority = 1)
    public void testGetAllBrandsPositive() {
        List<Brand> brands = givenUnauth()
                .when()
                .get("/brands")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .extract()
                .jsonPath()
                .getList(".", Brand.class);

        Assert.assertFalse(brands.isEmpty(), "Brands list should not be empty");
        Assert.assertNotNull(brands.get(0).getId(), "Brand id should not be null");
        Assert.assertNotNull(brands.get(0).getName(), "Brand name should not be null");
    }

    @Test(priority = 1)
    public void testGetAllBrandsNegativeMethodNotAllowed() {
        givenUnauth()
                .when()
                .delete("/brands")
                .then()
                .statusCode(405);
    }

    // 2. POST /brands
    @Test(priority = 2)
    public void testCreateBrandPositive() {
        String suffix = TestDataHelper.uniqueSuffix();
        brandName = "Brand_" + suffix;
        brandSlug = "brand-" + suffix;

        Brand created = givenUnauth()
                .body(new Brand(brandName, brandSlug))
                .when()
                .post("/brands")
                .then()
                .statusCode(201)
                .body("name", equalTo(brandName))
                .body("slug", equalTo(brandSlug))
                .extract()
                .as(Brand.class);

        Assert.assertNotNull(created.getId(), "Created brand ID must be present");
        brandId = created.getId();
        createdBrandIds.add(brandId);
    }

    @Test(priority = 2)
    public void testCreateBrandNegativeEmptyPayload() {
        givenUnauth()
                .body(new Brand())
                .when()
                .post("/brands")
                .then()
                .statusCode(422);
    }

    @Test(priority = 3, dependsOnMethods = "testCreateBrandPositive")
    public void testCreateBrandNegativeDuplicateSlug() {
        givenUnauth()
                .body(new Brand("Another_" + TestDataHelper.uniqueSuffix(), brandSlug))
                .when()
                .post("/brands")
                .then()
                .statusCode(anyOf(is(409), is(422)));
    }

    // 3. GET /brands/{brandId}
    @Test(priority = 3, dependsOnMethods = "testCreateBrandPositive")
    public void testGetBrandByIdPositive() {
        Brand fetched = givenUnauth()
                .when()
                .get("/brands/{brandId}", brandId)
                .then()
                .statusCode(200)
                .body("id", equalTo(brandId))
                .extract()
                .as(Brand.class);

        Assert.assertEquals(fetched.getName(), brandName);
    }

    @Test(priority = 3)
    public void testGetBrandByIdNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/brands/{brandId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 4. PUT /brands/{brandId}
    @Test(priority = 4, dependsOnMethods = "testCreateBrandPositive")
    public void testUpdateBrandPositive() {
        String newSuffix = TestDataHelper.uniqueSuffix();
        brandName = "UpdatedBrand_" + newSuffix;
        brandSlug = "updated-brand-" + newSuffix;

        Response response = givenUnauth()
                .body(new Brand(brandName, brandSlug))
                .when()
                .put("/brands/{brandId}", brandId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assert.assertTrue(response.asString().contains("true") || response.jsonPath().getBoolean("success"));
    }

    @Test(priority = 4)
    public void testUpdateBrandNegativeInvalidPayload() {
        givenUnauth()
                .body(new Brand("", ""))
                .when()
                .put("/brands/{brandId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 5. PATCH /brands/{brandId}
    @Test(priority = 5, dependsOnMethods = "testCreateBrandPositive")
    public void testPatchBrandPositive() {
        String patchedName = "PatchedBrand_" + TestDataHelper.uniqueSuffix();
        Brand patchBody = new Brand();
        patchBody.setName(patchedName);

        givenUnauth()
                .body(patchBody)
                .when()
                .patch("/brands/{brandId}", brandId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        brandName = patchedName;
    }

    @Test(priority = 5)
    public void testPatchBrandNegativeNotFound() {
        Brand patchBody = new Brand();
        patchBody.setName("GhostBrand");

        givenUnauth()
                .body(patchBody)
                .when()
                .patch("/brands/{brandId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 6. GET /brands/search
    @Test(priority = 6, dependsOnMethods = "testPatchBrandPositive")
    public void testSearchBrandsPositive() {
        givenUnauth()
                .queryParam("q", brandName)
                .when()
                .get("/brands/search")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("name", hasItem(brandName));
    }

    @Test(priority = 6)
    public void testSearchBrandsNegativeNoMatch() {
        givenUnauth()
                .queryParam("q", "NoSuchBrand_" + TestDataHelper.uniqueSuffix())
                .when()
                .get("/brands/search")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test(priority = 6)
    public void testQuerySearchBrandsPositive() {
        givenUnauth()
                .body(Map.of("q", "Forge"))
                .when()
                .request("QUERY", "/brands/search")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 6)
    public void testQuerySearchBrandsNegativeUnsupportedMediaType() {
        givenUnauth()
                .contentType("text/plain")
                .body("q=Forge")
                .when()
                .request("QUERY", "/brands/search")
                .then()
                .statusCode(415);
    }

    // 7. DELETE /brands/{brandId}
    @Test(priority = 7, dependsOnMethods = "testCreateBrandPositive")
    public void testDeleteBrandNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/brands/{brandId}", brandId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 8, dependsOnMethods = "testCreateBrandPositive")
    public void testDeleteBrandPositiveAdmin() {
        givenAdmin()
                .when()
                .delete("/brands/{brandId}", brandId)
                .then()
                .statusCode(204);

        createdBrandIds.remove(brandId);
    }
}
