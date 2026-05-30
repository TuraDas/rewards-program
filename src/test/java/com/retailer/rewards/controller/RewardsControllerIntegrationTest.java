package com.retailer.rewards.controller;

import com.retailer.rewards.model.CustomerRewardSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link RewardsController}.
 *
 * <p>Starts the full Spring Boot application on a random port and exercises
 * every REST endpoint via {@link TestRestTemplate}. The in-memory H2 database
 * is automatically pre-populated by
 * {@link com.retailer.rewards.config.DataInitializer} on startup, so these
 * tests rely on the known sample dataset (four customers, Jan–Mar 2024).</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RewardsControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    /**
     * Helper that builds the full URL for a given API path.
     *
     * @param path the path relative to the server root (e.g., {@code /api/rewards})
     * @return the absolute URL including the dynamic port
     */
    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    // ── GET /api/rewards ──────────────────────────────────────────────────────

    /**
     * The all-customers endpoint must return HTTP 200 with exactly four
     * customers (matching the seeded sample data).
     */
    @Test
    void getAllRewards_returns200WithAllFourCustomers() {
        ResponseEntity<List<CustomerRewardSummary>> response = restTemplate.exchange(
                url("/api/rewards"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CustomerRewardSummary>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(4, response.getBody().size());
    }

    /**
     * The response list must not be null and must contain non-null entries.
     */
    @Test
    void getAllRewards_responseBodyIsNotEmpty() {
        ResponseEntity<List<CustomerRewardSummary>> response = restTemplate.exchange(
                url("/api/rewards"),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CustomerRewardSummary>>() {}
        );

        assertNotNull(response.getBody());
        response.getBody().forEach(summary -> {
            assertNotNull(summary.getCustomerId());
            assertNotNull(summary.getCustomerName());
            assertNotNull(summary.getMonthlyPoints());
        });
    }

    // ── GET /api/rewards/{customerId} — happy path ────────────────────────────

    /**
     * Alice Johnson (CUST001) should return HTTP 200 with a total of 590 points.
     */
    @Test
    void getCustomerRewards_aliceJohnson_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Alice Johnson", response.getBody().getCustomerName());
        assertEquals(590L, response.getBody().getTotalPoints());
    }

    /**
     * Alice's January points must equal 120 ($120→90 + $80→30).
     */
    @Test
    void getCustomerRewards_aliceJohnson_januaryPointsAreCorrect() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertNotNull(response.getBody());
        Long januaryPoints = ((Number) response.getBody().getMonthlyPoints().get("2024-01")).longValue();
        assertEquals(120L, januaryPoints);
    }

    /**
     * Alice's monthly breakdown must cover exactly three distinct months.
     */
    @Test
    void getCustomerRewards_aliceJohnson_hasThreeMonthEntries() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getMonthlyPoints().size());
        assertTrue(response.getBody().getMonthlyPoints().containsKey("2024-01"));
        assertTrue(response.getBody().getMonthlyPoints().containsKey("2024-02"));
        assertTrue(response.getBody().getMonthlyPoints().containsKey("2024-03"));
    }

    /**
     * Bob Smith (CUST002) must return HTTP 200 with a total of 345 points.
     */
    @Test
    void getCustomerRewards_bobSmith_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST002"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(345L, response.getBody().getTotalPoints());
    }

    /**
     * Carol Williams (CUST003) must return HTTP 200 with a total of 350 points.
     */
    @Test
    void getCustomerRewards_carolWilliams_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST003"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(350L, response.getBody().getTotalPoints());
    }

    /**
     * David Brown (CUST004) must return HTTP 200 with a total of 645 points.
     */
    @Test
    void getCustomerRewards_davidBrown_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST004"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(645L, response.getBody().getTotalPoints());
    }

    // ── GET /api/rewards/{customerId} — error scenarios ───────────────────────

    /**
     * Requesting rewards for an unknown customer ID must return HTTP 404.
     */
    @Test
    void getCustomerRewards_unknownCustomerId_returns404() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/rewards/UNKNOWN"), Map.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    /**
     * The 404 error body must include the {@code status} field set to 404.
     */
    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsStatusCode() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/rewards/UNKNOWN"), Map.class);

        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().get("status"));
    }

    /**
     * The 404 error body must include a non-blank {@code message} field.
     */
    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsMessage() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/rewards/UNKNOWN"), Map.class);

        assertNotNull(response.getBody());
        String message = (String) response.getBody().get("message");
        assertNotNull(message);
        assertFalse(message.isBlank());
    }
}
