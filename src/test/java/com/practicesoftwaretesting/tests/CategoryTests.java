package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.Category;
import com.practicesoftwaretesting.utils.TestDataHelper;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Category endpoints (8 endpoints).
 */
public class CategoryTests extends BaseTest {

    private final List<String> createdCategoryIds = new ArrayList<>();
    private String categoryId;
    private String categoryName;
    private String categorySlug;

    @AfterClass(alwaysRun = true)
    public void cleanupCategories() {
        for (String id : createdCategoryIds) {
            try {
                givenAdmin().delete("/categories/{categoryId}", id);
            } catch (Exception ignored) {
            }
        }
    }

    // 1. GET /categories/tree
    @Test(priority = 1)
    public void testGetCategoriesTreePositive() {
        givenUnauth()
                .when()
                .get("/categories/tree")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].id", not(emptyOrNullString()));
    }

    @Test(priority = 1)
    public void testGetCategoriesTreeNegativeUnknownSlug() {
        givenUnauth()
                .queryParam("by_category_slug", "unknown-slug-" + TestDataHelper.uniqueSuffix())
                .when()
                .get("/categories/tree")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    // 2. GET /categories
    @Test(priority = 1)
    public void testGetAllCategoriesPositive() {
        List<Category> categories = givenUnauth()
                .when()
                .get("/categories")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .extract()
                .jsonPath()
                .getList(".", Category.class);

        Assert.assertFalse(categories.isEmpty());
        Assert.assertNotNull(categories.get(0).getName());
    }

    @Test(priority = 1)
    public void testGetAllCategoriesNegativeMethodNotAllowed() {
        givenUnauth()
                .when()
                .delete("/categories")
                .then()
                .statusCode(405);
    }

    // 3. POST /categories
    @Test(priority = 2)
    public void testCreateCategoryPositive() {
        String suffix = TestDataHelper.uniqueSuffix();
        categoryName = "Category_" + suffix;
        categorySlug = "category-" + suffix;

        Category created = givenUnauth()
                .body(new Category(categoryName, categorySlug, null))
                .when()
                .post("/categories")
                .then()
                .statusCode(201)
                .body("name", equalTo(categoryName))
                .body("slug", equalTo(categorySlug))
                .extract()
                .as(Category.class);

        categoryId = created.getId();
        Assert.assertNotNull(categoryId);
        createdCategoryIds.add(categoryId);
    }

    @Test(priority = 2)
    public void testCreateCategoryNegativeEmptyBody() {
        givenUnauth()
                .body(new Category())
                .when()
                .post("/categories")
                .then()
                .statusCode(422);
    }

    // 4. GET /categories/tree/{categoryId}
    @Test(priority = 3, dependsOnMethods = "testCreateCategoryPositive")
    public void testGetCategoryTreeByIdPositive() {
        givenUnauth()
                .when()
                .get("/categories/tree/{categoryId}", categoryId)
                .then()
                .statusCode(200)
                .body("id", equalTo(categoryId))
                .body("name", equalTo(categoryName));
    }

    @Test(priority = 3)
    public void testGetCategoryTreeByIdNegativeNotFound() {
        givenUnauth()
                .when()
                .get("/categories/tree/{categoryId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 5. PUT /categories/{categoryId}
    @Test(priority = 4, dependsOnMethods = "testCreateCategoryPositive")
    public void testUpdateCategoryPositive() {
        String suffix = TestDataHelper.uniqueSuffix();
        categoryName = "UpdatedCat_" + suffix;
        categorySlug = "updated-cat-" + suffix;

        givenUnauth()
                .body(new Category(categoryName, categorySlug, null))
                .when()
                .put("/categories/{categoryId}", categoryId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 4)
    public void testUpdateCategoryNegativeNotFound() {
        givenUnauth()
                .body(new Category("NoCat", "no-cat-" + TestDataHelper.uniqueSuffix(), null))
                .when()
                .put("/categories/{categoryId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 6. PATCH /categories/{categoryId}
    @Test(priority = 5, dependsOnMethods = "testCreateCategoryPositive")
    public void testPatchCategoryPositive() {
        String patchedName = "PatchedCat_" + TestDataHelper.uniqueSuffix();
        Category patch = new Category();
        patch.setName(patchedName);

        givenUnauth()
                .body(patch)
                .when()
                .patch("/categories/{categoryId}", categoryId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        categoryName = patchedName;
    }

    @Test(priority = 5)
    public void testPatchCategoryNegativeNotFound() {
        Category patch = new Category();
        patch.setName("NonExistentPatch");

        givenUnauth()
                .body(patch)
                .when()
                .patch("/categories/{categoryId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(anyOf(is(404), is(422)));
    }

    // 7. GET /categories/search
    @Test(priority = 6, dependsOnMethods = "testPatchCategoryPositive")
    public void testSearchCategoryPositive() {
        givenUnauth()
                .queryParam("q", categoryName)
                .when()
                .get("/categories/search")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("name", hasItem(categoryName));
    }

    @Test(priority = 6)
    public void testSearchCategoryNegativeNoMatch() {
        givenUnauth()
                .queryParam("q", "MissingCategory_" + TestDataHelper.uniqueSuffix())
                .when()
                .get("/categories/search")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test(priority = 6)
    public void testQuerySearchCategoryPositive() {
        givenUnauth()
                .body(Map.of("q", "Hand"))
                .when()
                .request("QUERY", "/categories/search")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 6)
    public void testQuerySearchCategoryNegativeUnsupportedMediaType() {
        givenUnauth()
                .contentType("text/plain")
                .body("q=Hand")
                .when()
                .request("QUERY", "/categories/search")
                .then()
                .statusCode(415);
    }

    @Test(priority = 6)
    public void testQueryCategoryTreePositive() {
        givenUnauth()
                .body(Map.of())
                .when()
                .request("QUERY", "/categories/tree")
                .then()
                .statusCode(200);
    }

    @Test(priority = 6)
    public void testQueryCategoryTreeNegativeUnsupportedMediaType() {
        givenUnauth()
                .contentType("text/plain")
                .body("q=test")
                .when()
                .request("QUERY", "/categories/tree")
                .then()
                .statusCode(415);
    }

    // 8. DELETE /categories/{categoryId}
    @Test(priority = 7, dependsOnMethods = "testCreateCategoryPositive")
    public void testDeleteCategoryNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/categories/{categoryId}", categoryId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 8, dependsOnMethods = "testCreateCategoryPositive")
    public void testDeleteCategoryPositiveAdmin() {
        givenAdmin()
                .when()
                .delete("/categories/{categoryId}", categoryId)
                .then()
                .statusCode(204);

        createdCategoryIds.remove(categoryId);
    }
}
