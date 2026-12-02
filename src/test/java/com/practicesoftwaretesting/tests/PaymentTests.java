package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.PaymentRequest;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for Payment endpoint (1 endpoint).
 */
public class PaymentTests extends BaseTest {

    // 1. POST /payment/check
    @Test(priority = 1)
    public void testCheckPaymentPositiveCashOnDelivery() {
        PaymentRequest request = new PaymentRequest("cash-on-delivery", Collections.emptyMap());

        givenUnauth()
                .body(request)
                .when()
                .post("/payment/check")
                .then()
                .statusCode(200)
                .body("message", equalTo("Payment was successful"));
    }

    @Test(priority = 1)
    public void testCheckPaymentPositiveBankTransfer() {
        PaymentRequest request = new PaymentRequest("bank-transfer", Map.of(
                "bank_name", "ING",
                "account_name", "John Doe",
                "account_number", "123456789"
        ));

        givenUnauth()
                .body(request)
                .when()
                .post("/payment/check")
                .then()
                .statusCode(200)
                .body("message", equalTo("Payment was successful"));
    }

    @Test(priority = 1)
    public void testCheckPaymentNegativeInvalidMethod() {
        PaymentRequest request = new PaymentRequest("crypto-coin", Collections.emptyMap());

        givenUnauth()
                .body(request)
                .when()
                .post("/payment/check")
                .then()
                .statusCode(anyOf(is(200), is(400), is(422)));
    }
}
