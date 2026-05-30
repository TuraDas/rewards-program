package com.retailer.rewards.controller;

import com.retailer.rewards.model.CustomerRewardSummary;
import com.retailer.rewards.service.RewardsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing the customer rewards endpoints.
 *
 * <p>All endpoints are served under the base path {@code /api/rewards}.
 * Exception handling is delegated to
 * {@link com.retailer.rewards.exception.GlobalExceptionHandler}, so this
 * controller focuses solely on routing and response construction.</p>
 */
@RestController
@RequestMapping("/api/rewards")
public class RewardsController {

    private final RewardsService rewardsService;

    /**
     * Constructs the controller with its required service dependency.
     *
     * @param rewardsService the service used to compute reward summaries
     */
    @Autowired
    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    /**
     * Returns the reward point summary for every customer in the system.
     *
     * <p>Each summary includes per-month point totals and a grand total.
     * Months are derived dynamically from the transaction data; no month
     * values are hardcoded.</p>
     *
     * @return 200 OK with a list of {@link CustomerRewardSummary} objects,
     *         sorted by customer ID; an empty list if no transactions exist
     */
    @GetMapping
    public ResponseEntity<List<CustomerRewardSummary>> getAllCustomerRewards() {
        return ResponseEntity.ok(rewardsService.getAllCustomerRewards());
    }

    /**
     * Returns the reward point summary for the customer identified by
     * {@code customerId}.
     *
     * @param customerId the unique customer identifier (path variable)
     * @return 200 OK with the customer's {@link CustomerRewardSummary},
     *         or 404 Not Found if the customer ID has no transactions on record
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerRewardSummary> getCustomerRewards(
            @PathVariable String customerId) {
        return ResponseEntity.ok(rewardsService.getCustomerRewards(customerId));
    }
}
