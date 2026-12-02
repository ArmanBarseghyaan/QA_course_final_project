package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.config.ApiConfig;
import com.practicesoftwaretesting.utils.AuthHelper;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeSuite;

/**
 * Base class for all API test classes. Initializes RestAssured & Jackson configuration once per suite.
 */
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        ApiConfig.initRestAssured();
    }

    protected RequestSpecification givenUnauth() {
        return RestAssured.given().spec(ApiConfig.baseSpec());
    }

    protected RequestSpecification givenAuth(String token) {
        return RestAssured.given().spec(ApiConfig.authSpec(token));
    }

    protected RequestSpecification givenAdmin() {
        return givenAuth(AuthHelper.getAdminToken());
    }

    protected RequestSpecification givenCustomer() {
        return givenAuth(AuthHelper.getCustomerToken());
    }
}
