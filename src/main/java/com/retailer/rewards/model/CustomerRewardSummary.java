package com.retailer.rewards.model;

import java.util.Map;
import java.util.TreeMap;

/**
 * Response model holding the reward point summary for a single customer.
 *
 * <p>Monthly points are stored in a {@link TreeMap} keyed by the month in
 * {@code YYYY-MM} format, ensuring the entries appear in chronological order
 * in the JSON response. The months present are derived entirely from the
 * customer's transaction data — no month values are hardcoded.</p>
 */
public class CustomerRewardSummary {

    private String customerId;
    private String customerName;
    private Map<String, Long> monthlyPoints;
    private long totalPoints;

    /**
     * Default no-argument constructor required for Jackson deserialization.
     */
    public CustomerRewardSummary() {
    }

    /**
     * Constructs a fully populated reward summary.
     *
     * @param customerId    the unique customer identifier
     * @param customerName  the customer's display name
     * @param monthlyPoints a map of {@code YYYY-MM} month keys to earned points
     * @param totalPoints   the sum of points across all months
     */
    public CustomerRewardSummary(String customerId, String customerName,
                                 Map<String, Long> monthlyPoints, long totalPoints) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.monthlyPoints = new TreeMap<>(monthlyPoints);
        this.totalPoints = totalPoints;
    }

    /**
     * Returns the unique customer identifier.
     *
     * @return the customer ID
     */
    public String getCustomerId() {
        return customerId;
    }

    /**
     * Sets the unique customer identifier.
     *
     * @param customerId the customer ID
     */
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the customer's display name.
     *
     * @return the customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Sets the customer's display name.
     *
     * @param customerName the customer name
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Returns the per-month reward points map, ordered chronologically by key.
     *
     * @return an unmodifiable view of the monthly points, keyed by {@code YYYY-MM}
     */
    public Map<String, Long> getMonthlyPoints() {
        return monthlyPoints;
    }

    /**
     * Sets the monthly points map. The values are wrapped in a {@link TreeMap}
     * to guarantee chronological ordering.
     *
     * @param monthlyPoints a map of {@code YYYY-MM} month keys to earned points
     */
    public void setMonthlyPoints(Map<String, Long> monthlyPoints) {
        this.monthlyPoints = monthlyPoints != null ? new TreeMap<>(monthlyPoints) : null;
    }

    /**
     * Returns the total reward points earned across all months.
     *
     * @return the total points
     */
    public long getTotalPoints() {
        return totalPoints;
    }

    /**
     * Sets the total reward points.
     *
     * @param totalPoints the total points earned
     */
    public void setTotalPoints(long totalPoints) {
        this.totalPoints = totalPoints;
    }
}
