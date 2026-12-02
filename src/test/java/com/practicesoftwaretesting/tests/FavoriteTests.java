package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.FavoriteRequest;
import com.practicesoftwaretesting.utils.AuthHelper;
import com.practicesoftwaretesting.utils.TestDataHelper;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Favorite endpoints (4 endpoints).
 */
public class FavoriteTests extends BaseTest {

    private AuthHelper.RegisteredUser user;
    private String productId;
    private String favoriteId;

    @BeforeClass(alwaysRun = true)
    public void setupUser() {
        user = AuthHelper.registerAndLoginFreshUser();
        productId = TestDataHelper.findInStockProductId();
    }

    @AfterClass(alwaysRun = true)
    public void cleanupUser() {
        if (user != null) {
            AuthHelper.deleteUserQuietly(user.id());
        }
    }

    // 1. POST /favorites
    @Test(priority = 1)
    public void testCreateFavoritePositive() {
        favoriteId = givenAuth(user.token())
                .body(new FavoriteRequest(productId))
                .when()
                .post("/favorites")
                .then()
                .statusCode(201)
                .body("product_id", equalTo(productId))
                .extract()
                .jsonPath()
                .getString("id");

        Assert.assertNotNull(favoriteId);
    }

    @Test(priority = 1)
    public void testCreateFavoriteNegativeUnauthorized() {
        givenUnauth()
                .body(new FavoriteRequest(productId))
                .when()
                .post("/favorites")
                .then()
                .statusCode(401);
    }

    // 2. GET /favorites
    @Test(priority = 2, dependsOnMethods = "testCreateFavoritePositive")
    public void testGetFavoritesPositive() {
        givenAuth(user.token())
                .when()
                .get("/favorites")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("id", hasItem(favoriteId));
    }

    @Test(priority = 2)
    public void testGetFavoritesNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/favorites")
                .then()
                .statusCode(401);
    }

    // 3. GET /favorites/{favoriteId}
    @Test(priority = 3, dependsOnMethods = "testCreateFavoritePositive")
    public void testGetFavoriteByIdPositive() {
        givenAuth(user.token())
                .when()
                .get("/favorites/{favoriteId}", favoriteId)
                .then()
                .statusCode(200)
                .body("id", equalTo(favoriteId))
                .body("product_id", equalTo(productId));
    }

    @Test(priority = 3)
    public void testGetFavoriteByIdNegativeNotFound() {
        givenAuth(user.token())
                .when()
                .get("/favorites/{favoriteId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 4. DELETE /favorites/{favoriteId}
    @Test(priority = 4, dependsOnMethods = "testCreateFavoritePositive")
    public void testDeleteFavoriteNegativeUnauthorized() {
        givenUnauth()
                .when()
                .delete("/favorites/{favoriteId}", favoriteId)
                .then()
                .statusCode(401);
    }

    @Test(priority = 5, dependsOnMethods = "testGetFavoriteByIdPositive")
    public void testDeleteFavoritePositive() {
        givenAuth(user.token())
                .when()
                .delete("/favorites/{favoriteId}", favoriteId)
                .then()
                .statusCode(204);
    }
}
