package com.example.e2e;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class OrderFlowIT {
    private static final String ORDERS_URL = "http://localhost:8081/api/orders";
    private static final String CORRELATION_ID = "X-Correlation-ID";
    private static final String UUID_PATTERN = "(?i)[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}";

    @BeforeAll
    static void waitForServices() {
        HttpRequest request = HttpRequest.newBuilder(URI.create(ORDERS_URL))
                .timeout(Duration.ofSeconds(4))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(orderBody("1", 1)))
                .build();

        try (HttpClient client = HttpClient.newHttpClient()) {
            await("Order and pricing services ready: POST " + ORDERS_URL)
                    .atMost(Duration.ofSeconds(30))
                    .pollInterval((attempt, _) -> Duration.ofMillis(Math.min(100L * attempt, 1000)))
                    .untilAsserted(() -> {
                        try {
                            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
                            assertEquals(200, response.statusCode(), response.body());
                        } catch (IOException exception) {
                            fail("Order request failed: " + exception, exception);
                        }
                    });
        }
    }

    @Test
    void shouldCreateOrderWithoutDiscount() {
        order("1", 2).post(ORDERS_URL).then()
                .statusCode(200)
                .header(CORRELATION_ID, matchesPattern(UUID_PATTERN))
                .body("orderId", matchesPattern(UUID_PATTERN))
                .body("status", equalTo("CONFIRMED"))
                .body("productId", equalTo("1"))
                .body("quantity", equalTo(2))
                .body("unitPrice", equalTo(50.0f))
                .body("discountPercentage", equalTo(0))
                .body("discountAmount", equalTo(0.0f))
                .body("totalPrice", equalTo(100.0f))
                .body("currency", equalTo("EUR"));
    }

    @Test
    void shouldApplyTenPercentDiscountForFiveItems() {
        order("1", 5).post(ORDERS_URL).then()
                .statusCode(200)
                .body("subtotal", equalTo(250.0f))
                .body("discountPercentage", equalTo(10))
                .body("discountAmount", equalTo(25.0f))
                .body("totalPrice", equalTo(225.0f));
    }

    @Test
    void shouldApplyTwentyPercentDiscountForTenItems() {
        order("2", 10).post(ORDERS_URL).then()
                .statusCode(200)
                .body("subtotal", equalTo(250.0f))
                .body("discountPercentage", equalTo(20))
                .body("discountAmount", equalTo(50.0f))
                .body("totalPrice", equalTo(200.0f));
    }

    @Test
    void shouldForwardUnknownProductErrorFromPricing() {
        order("999", 1).header(CORRELATION_ID, "e2e-unknown-product")
                .post(ORDERS_URL).then()
                .statusCode(404)
                .header(CORRELATION_ID, "e2e-unknown-product")
                .body("code", equalTo("PRODUCT_NOT_FOUND"))
                .body("message", equalTo("Product 999 not found"))
                .body("$", not(hasKey("correlationId")));
    }

    @Test
    void shouldPreserveCorrelationId() {
        order("1", 1).header(CORRELATION_ID, "e2e-order")
                .post(ORDERS_URL).then()
                .statusCode(200)
                .header(CORRELATION_ID, "e2e-order");
    }

    @Test
    void shouldRejectNegativeQuantity() {
        order("1", -1).post(ORDERS_URL).then()
                .statusCode(400)
                .body("code", equalTo("INVALID_QUANTITY"));
    }

    private RequestSpecification order(String productId, int quantity) {
        return given().contentType(ContentType.JSON).body(orderBody(productId, quantity));
    }

    private static String orderBody(String productId, int quantity) {
        return """
                {"productId": "%s", "quantity": %d}
                """.formatted(productId, quantity);
    }
}
