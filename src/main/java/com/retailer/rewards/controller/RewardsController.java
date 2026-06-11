package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.service.RewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for the rewards program.
 * Handles HTTP requests and delegates to RewardsService.
 */
@Tag(name = "Rewards", description = "Customer reward points API")
@RestController
@RequestMapping("/api/rewards")
public class RewardsController {

    private static final Logger logger = LoggerFactory.getLogger(RewardsController.class);

    private final RewardsService rewardsService;

    @Autowired
    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    /**
     * Returns reward summaries for all customers, ordered by customer ID.
     */
    @Operation(summary = "Get reward summaries for all customers")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public ResponseEntity<List<CustomerRewardSummary>> getAllCustomerRewards() {
        logger.info("GET /api/rewards - fetching all customer reward summaries");
        return ResponseEntity.ok(rewardsService.getAllCustomerRewards());
    }

    /**
     * Returns the reward summary for a single customer.
     * Returns 404 if the customer has no transactions in the calculation window.
     */
    @Operation(summary = "Get reward summary for a specific customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerRewardSummary> getCustomerRewards(@PathVariable String customerId) {
        logger.info("GET /api/rewards/{} - fetching reward summary", customerId);
        return ResponseEntity.ok(rewardsService.getCustomerRewards(customerId));
    }
}
