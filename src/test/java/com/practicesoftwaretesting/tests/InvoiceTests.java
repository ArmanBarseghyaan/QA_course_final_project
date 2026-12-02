package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.models.InvoiceRequest;
import com.practicesoftwaretesting.utils.AuthHelper;
import com.practicesoftwaretesting.utils.TestDataHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Positive and negative TestNG tests for all Invoice endpoints (10 endpoints).
 */
public class InvoiceTests extends BaseTest {

    private AuthHelper.RegisteredUser user;
    private String invoiceId;
    private String invoiceNumber;
    private String invoiceCartId;

    @BeforeClass(alwaysRun = true)
    public void setupUser() {
        user = AuthHelper.registerAndLoginFreshUser();
    }

    @AfterClass(alwaysRun = true)
    public void cleanupUser() {
        if (user != null) {
            AuthHelper.deleteUserQuietly(user.id());
        }
    }

    // 1. POST /invoices
    @Test(priority = 1)
    public void testCreateInvoicePositive() {
        String cartId = TestDataHelper.createCartWithInStockItem();
        invoiceCartId = cartId;
        InvoiceRequest req = TestDataHelper.buildValidInvoiceRequest(cartId);

        Response response = givenAuth(user.token())
                .body(req)
                .when()
                .post("/invoices")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("id", not(emptyOrNullString()))
                .body("invoice_number", not(emptyOrNullString()))
                .extract()
                .response();

        invoiceId = response.jsonPath().getString("id");
        invoiceNumber = response.jsonPath().getString("invoice_number");
        Assert.assertNotNull(invoiceId);
        Assert.assertNotNull(invoiceNumber);
    }

    @Test(priority = 1)
    public void testCreateInvoiceNegativeUnauthorized() {
        InvoiceRequest req = TestDataHelper.buildValidInvoiceRequest(TestDataHelper.NON_EXISTENT_ID);
        givenUnauth()
                .body(req)
                .when()
                .post("/invoices")
                .then()
                .statusCode(401);
    }

    @Test(priority = 1)
    public void testCreateInvoiceNegativeMismatchedCityCountry() {
        String cartId = TestDataHelper.createCartWithInStockItem();
        InvoiceRequest req = TestDataHelper.buildValidInvoiceRequest(cartId);
        req.setBillingCountry("Austria");
        req.setBillingCity("Steensel");

        givenAuth(user.token())
                .body(req)
                .when()
                .post("/invoices")
                .then()
                .statusCode(422);

        givenUnauth().delete("/carts/{cartId}", cartId);
    }

    // 2. POST /invoices/guest
    @Test(priority = 2)
    public void testCreateGuestInvoicePositive() {
        String cartId = TestDataHelper.createCartWithInStockItem();
        InvoiceRequest req = TestDataHelper.buildValidInvoiceRequest(cartId);
        req.setGuestEmail("guest_" + TestDataHelper.uniqueSuffix() + "@example.com");
        req.setGuestFirstName("Guest");
        req.setGuestLastName("Buyer");

        givenUnauth()
                .body(req)
                .when()
                .post("/invoices/guest")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("id", not(emptyOrNullString()))
                .body("invoice_number", not(emptyOrNullString()));
    }

    @Test(priority = 2)
    public void testCreateGuestInvoiceNegativeMissingGuestFields() {
        InvoiceRequest req = TestDataHelper.buildValidInvoiceRequest(TestDataHelper.NON_EXISTENT_ID);

        givenUnauth()
                .body(req)
                .when()
                .post("/invoices/guest")
                .then()
                .statusCode(422);
    }

    // 3. GET /invoices
    @Test(priority = 3, dependsOnMethods = "testCreateInvoicePositive")
    public void testGetInvoicesPositive() {
        givenAuth(user.token())
                .queryParam("page", 1)
                .when()
                .get("/invoices")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 3)
    public void testGetInvoicesNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/invoices")
                .then()
                .statusCode(401);
    }

    // 4. GET /invoices/{invoiceId}
    @Test(priority = 4, dependsOnMethods = "testCreateInvoicePositive")
    public void testGetInvoiceByIdPositive() {
        givenAuth(user.token())
                .when()
                .get("/invoices/{invoiceId}", invoiceId)
                .then()
                .statusCode(200)
                .body("id", equalTo(invoiceId))
                .body("invoice_number", equalTo(invoiceNumber));
    }

    @Test(priority = 4)
    public void testGetInvoiceByIdNegativeNotFound() {
        givenAdmin()
                .when()
                .get("/invoices/{invoiceId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(404);
    }

    // 5. PUT /invoices/{invoiceId}
    @Test(priority = 5, dependsOnMethods = "testCreateInvoicePositive")
    public void testUpdateInvoicePositive() {
        InvoiceRequest update = new InvoiceRequest();
        update.setBillingStreet("Lesingel 99");
        update.setBillingCity("Steensel");
        update.setBillingState("Noord-Holland");
        update.setBillingCountry("NL");
        update.setBillingPostalCode("1012AB");
        update.setPaymentMethod("cash-on-delivery");
        update.setPaymentDetails(Map.of());
        update.setCartId(invoiceCartId);

        givenAuth(user.token())
                .body(update)
                .when()
                .put("/invoices/{invoiceId}", invoiceId)
                .then()
                .statusCode(200);
    }

    @Test(priority = 5)
    public void testUpdateInvoiceNegativeUnauthorized() {
        givenUnauth()
                .body("{}")
                .when()
                .put("/invoices/{invoiceId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(401);
    }

    // 6. PATCH /invoices/{invoiceId}
    @Test(priority = 6, dependsOnMethods = "testCreateInvoicePositive")
    public void testPatchInvoicePositive() {
        givenAuth(user.token())
                .body(Map.of(
                        "billing_street", "Lesingel 100",
                        "billing_city", "Steensel",
                        "billing_country", "NL"
                ))
                .when()
                .patch("/invoices/{invoiceId}", invoiceId)
                .then()
                .statusCode(200);
    }

    @Test(priority = 6)
    public void testPatchInvoiceNegativeUnauthorized() {
        givenUnauth()
                .body(Map.of("billing_street", "Blocked"))
                .when()
                .patch("/invoices/{invoiceId}", TestDataHelper.NON_EXISTENT_ID)
                .then()
                .statusCode(401);
    }

    // 7. PUT /invoices/{invoiceId}/status
    @Test(priority = 7, dependsOnMethods = "testCreateInvoicePositive")
    public void testUpdateInvoiceStatusPositiveAdmin() {
        givenAdmin()
                .body(Map.of(
                        "status", "AWAITING_SHIPMENT",
                        "status_message", "Order packed and ready"
                ))
                .when()
                .put("/invoices/{invoiceId}/status", invoiceId)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test(priority = 7, dependsOnMethods = "testCreateInvoicePositive")
    public void testUpdateInvoiceStatusNegativeInvalidStatus() {
        givenAdmin()
                .body(Map.of("status", "UNKNOWN_STATUS"))
                .when()
                .put("/invoices/{invoiceId}/status", invoiceId)
                .then()
                .statusCode(422);
    }

    // 8. GET /invoices/search
    @Test(priority = 8, dependsOnMethods = "testCreateInvoicePositive")
    public void testSearchInvoicesPositive() {
        givenAdmin()
                .queryParam("q", invoiceNumber)
                .when()
                .get("/invoices/search")
                .then()
                .statusCode(200)
                .body("data.size()", greaterThanOrEqualTo(1));
    }

    @Test(priority = 8)
    public void testSearchInvoicesNegativeUnauthorized() {
        givenUnauth()
                .queryParam("q", "INV")
                .when()
                .get("/invoices/search")
                .then()
                .statusCode(401);
    }

    @Test(priority = 8)
    public void testQuerySearchInvoicesPositive() {
        givenAdmin()
                .body(Map.of("q", "INV"))
                .when()
                .request("QUERY", "/invoices/search")
                .then()
                .statusCode(200)
                .body("data", notNullValue());
    }

    @Test(priority = 8)
    public void testQuerySearchInvoicesNegativeUnsupportedMediaType() {
        givenAdmin()
                .contentType("text/plain")
                .body("q=INV")
                .when()
                .request("QUERY", "/invoices/search")
                .then()
                .statusCode(415);
    }

    // 9. GET /invoices/{invoice_number}/download-pdf-status
    @Test(priority = 9, dependsOnMethods = "testCreateInvoicePositive")
    public void testDownloadPdfStatusPositive() {
        givenAuth(user.token())
                .when()
                .get("/invoices/{invoice_number}/download-pdf-status", invoiceNumber)
                .then()
                .statusCode(anyOf(is(200), is(400)));
    }

    @Test(priority = 9)
    public void testDownloadPdfStatusNegativeUnauthorized() {
        givenUnauth()
                .when()
                .get("/invoices/{invoice_number}/download-pdf-status", "INV-0000000")
                .then()
                .statusCode(401);
    }

    // 10. GET /invoices/{invoice_number}/download-pdf
    @Test(priority = 10, dependsOnMethods = "testCreateInvoicePositive")
    public void testDownloadPdfPositiveOrInitiated() {
        Response statusResp = givenAuth(user.token())
                .when()
                .get("/invoices/{invoice_number}/download-pdf-status", invoiceNumber);
        String pdfStatus = statusResp.jsonPath().getString("status");

        Response pdfResp = givenAuth(user.token())
                .when()
                .get("/invoices/{invoice_number}/download-pdf", invoiceNumber);

        if ("COMPLETED".equals(pdfStatus)) {
            Assert.assertEquals(pdfResp.statusCode(), 200);
        } else {
            // Deployed demo environment may not run an async queue worker for freshly created invoices
            Assert.assertTrue(pdfResp.statusCode() == 200 || pdfResp.statusCode() == 404,
                    "Expected 200 (PDF ready) or 404 (PDF not generated yet), got " + pdfResp.statusCode());
        }
    }

    @Test(priority = 10)
    public void testDownloadPdfNegativeNotFound() {
        givenAdmin()
                .when()
                .get("/invoices/{invoice_number}/download-pdf", "INV-NONEXISTENT-999999")
                .then()
                .statusCode(404);
    }
}
