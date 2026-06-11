package com.retailer.rewards.dto;

import java.util.Map;
import java.util.TreeMap;

/**
 * Response DTO containing a customer's reward point summary.
 * Monthly points are stored in a TreeMap so keys are always in chronological order.
 */
public class CustomerRewardSummary {

    private String customerId;
    private String customerName;
    private Map<String, Long> monthlyPoints;
    private long totalPoints;

    public CustomerRewardSummary() {
    }

    public CustomerRewardSummary(String customerId, String customerName,
                                 Map<String, Long> monthlyPoints, long totalPoints) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.monthlyPoints = new TreeMap<>(monthlyPoints);
        this.totalPoints = totalPoints;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Map<String, Long> getMonthlyPoints() {
        return monthlyPoints;
    }

    public void setMonthlyPoints(Map<String, Long> monthlyPoints) {
        this.monthlyPoints = monthlyPoints != null ? new TreeMap<>(monthlyPoints) : null;
    }

    public long getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(long totalPoints) {
        this.totalPoints = totalPoints;
    }
}
