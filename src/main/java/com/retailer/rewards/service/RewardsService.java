package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardSummary;

import java.util.List;

/**
 * Service interface for the rewards program.
 * Calculates and aggregates reward points from customer transaction history.
 */
public interface RewardsService {

    /**
     * Returns reward summaries for all customers within the configured calculation window,
     * sorted by customer ID.
     */
    List<CustomerRewardSummary> getAllCustomerRewards();

    /**
     * Returns the reward summary for a specific customer within the calculation window.
     *
     * @throws com.retailer.rewards.exception.CustomerNotFoundException if no transactions
     *         are found for the given customer ID
     */
    CustomerRewardSummary getCustomerRewards(String customerId);
}
