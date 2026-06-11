package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for RewardsController.
 * Starts the full Spring Boot application and tests all endpoints via HTTP.
 * The H2 database is pre-seeded by data.sql on startup with 6 customers over 3 months.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RewardsControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void getAllRewards_returns200WithAllSixCustomers() {
        ResponseEntity<List<CustomerRewardSummary>> response = restTemplate.exchange(
                url("/api/rewards"), HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardSummary>>() {});

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(6, response.getBody().size());
    }

    @Test
    void getAllRewards_responseBodyContainsNonNullCustomerFields() {
        ResponseEntity<List<CustomerRewardSummary>> response = restTemplate.exchange(
                url("/api/rewards"), HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardSummary>>() {});

        assertNotNull(response.getBody());
        response.getBody().forEach(summary -> {
            assertNotNull(summary.getCustomerId());
            assertNotNull(summary.getCustomerName());
            assertNotNull(summary.getMonthlyPoints());
        });
    }

    @Test
    void getAllRewards_resultsSortedByCustomerIdAscending() {
        ResponseEntity<List<CustomerRewardSummary>> response = restTemplate.exchange(
                url("/api/rewards"), HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardSummary>>() {});

        assertNotNull(response.getBody());
        List<CustomerRewardSummary> summaries = response.getBody();
        assertEquals("CUST001", summaries.get(0).getCustomerId());
        assertEquals("CUST002", summaries.get(1).getCustomerId());
        assertEquals("CUST003", summaries.get(2).getCustomerId());
        assertEquals("CUST004", summaries.get(3).getCustomerId());
        assertEquals("CUST005", summaries.get(4).getCustomerId());
        assertEquals("CUST006", summaries.get(5).getCustomerId());
    }

    @Test
    void getCustomerRewards_aliceJohnson_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Alice Johnson", response.getBody().getCustomerName());
        assertEquals(590L, response.getBody().getTotalPoints());
    }

    @Test
    void getCustomerRewards_aliceJohnson_oldestMonthPointsAreCorrect() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertNotNull(response.getBody());
        String twoMonthsAgo = YearMonth.now().minusMonths(2).toString();
        Long points = ((Number) response.getBody().getMonthlyPoints().get(twoMonthsAgo)).longValue();
        assertEquals(120L, points); // $120->90pts + $80->30pts
    }

    @Test
    void getCustomerRewards_aliceJohnson_hasThreeMonthEntries() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST001"), CustomerRewardSummary.class);

        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getMonthlyPoints().size());
        assertTrue(response.getBody().getMonthlyPoints().containsKey(YearMonth.now().minusMonths(2).toString()));
        assertTrue(response.getBody().getMonthlyPoints().containsKey(YearMonth.now().minusMonths(1).toString()));
        assertTrue(response.getBody().getMonthlyPoints().containsKey(YearMonth.now().toString()));
    }

    @Test
    void getCustomerRewards_bobSmith_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST002"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(345L, response.getBody().getTotalPoints());
    }

    @Test
    void getCustomerRewards_carolWilliams_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST003"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(350L, response.getBody().getTotalPoints());
    }

    @Test
    void getCustomerRewards_davidBrown_returns200WithCorrectTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST004"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(645L, response.getBody().getTotalPoints());
    }

    @Test
    void getCustomerRewards_eveAdams_allTransactionsBelowThreshold_totalPointsAreZero() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST005"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0L, response.getBody().getTotalPoints());
        assertEquals(3, response.getBody().getMonthlyPoints().size());
    }

    @Test
    void getCustomerRewards_frankMiller_singleMonthBoundaryValues_correctTotal() {
        ResponseEntity<CustomerRewardSummary> response = restTemplate.getForEntity(
                url("/api/rewards/CUST006"), CustomerRewardSummary.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        // $51->1pt + $100->50pts + $101->52pts = 103pts, all in the same month
        assertEquals(103L, response.getBody().getTotalPoints());
        assertEquals(1, response.getBody().getMonthlyPoints().size());
        assertTrue(response.getBody().getMonthlyPoints().containsKey(YearMonth.now().minusMonths(2).toString()));
    }

    @Test
    void getCustomerRewards_unknownCustomerId_returns404() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url("/api/rewards/UNKNOWN"), HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsStatusCode() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url("/api/rewards/UNKNOWN"), HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().get("status"));
    }

    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsMessage() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url("/api/rewards/UNKNOWN"), HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        assertNotNull(response.getBody());
        String message = (String) response.getBody().get("message");
        assertNotNull(message);
        assertFalse(message.isBlank());
    }

    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsErrorLabel() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url("/api/rewards/UNKNOWN"), HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        assertNotNull(response.getBody());
        assertEquals("Not Found", response.getBody().get("error"));
    }

    @Test
    void getCustomerRewards_unknownCustomerId_errorBodyContainsTimestamp() {
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url("/api/rewards/UNKNOWN"), HttpMethod.GET, null,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().get("timestamp"));
    }
}
