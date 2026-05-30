package com.retailer.rewards.service;

import com.retailer.rewards.model.CustomerRewardSummary;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface defining the business operations for the rewards program.
 *
 * <p>Implementations are responsible for applying the rewards formula to
 * transaction amounts and aggregating results per customer per calendar month.
 * The months included in each summary are derived dynamically from the data —
 * no month values are hardcoded.</p>
 */
public interface RewardsService {

    /**
     * Calculates the reward points earned for a single purchase amount.
     *
     * <p>The formula applied is:
     * <ul>
     *   <li>0 points for amounts at or below $50</li>
     *   <li>1 point per dollar spent between $51 and $100</li>
     *   <li>2 points per dollar spent above $100, plus 50 points for the $50–$100 band</li>
     * </ul>
     * Fractional dollars (cents) are truncated before the formula is applied.
     * For example: $120.75 is treated as $120 and earns 90 points.</p>
     *
     * @param amount the purchase amount in USD; must not be {@code null} or negative
     * @return the reward points earned for the given amount
     * @throws com.retailer.rewards.exception.InvalidTransactionAmountException
     *         if {@code amount} is {@code null} or negative
     */
    long calculatePoints(BigDecimal amount);

    /**
     * Returns reward summaries for every customer present in the transaction records.
     *
     * <p>Each summary contains per-month point totals and an overall total. Months
     * are derived dynamically from transaction dates, so the result adapts to
     * whatever data is stored.</p>
     *
     * @return a list of customer reward summaries; never {@code null}, may be empty
     */
    List<CustomerRewardSummary> getAllCustomerRewards();

    /**
     * Returns the reward summary for a specific customer.
     *
     * @param customerId the unique customer identifier
     * @return the customer's monthly and total reward points
     * @throws com.retailer.rewards.exception.CustomerNotFoundException
     *         if no transactions exist for the given customer ID
     */
    CustomerRewardSummary getCustomerRewards(String customerId);
}
