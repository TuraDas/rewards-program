package com.retailer.rewards.util;

import com.retailer.rewards.exception.InvalidTransactionAmountException;

import java.math.BigDecimal;

/**
 * Utility class for calculating reward points from a purchase amount.
 *
 * Points formula (cents are truncated, only whole dollars count):
 *   $0 - $50    : 0 points
 *   $51 - $100  : 1 point per dollar over $50
 *   Over $100   : 2 points per dollar over $100, plus 50 points
 *
 * Example: $120 earns 2 x (120 - 100) + 50 = 90 points
 */
public final class RewardsCalculator {

    private RewardsCalculator() {
    }

    /**
     * Calculates reward points for a given purchase amount.
     * Cents are truncated before applying the formula.
     *
     * @param amount purchase amount; must not be null or negative
     * @return reward points earned (always >= 0)
     * @throws InvalidTransactionAmountException if amount is null or negative
     */
    public static long calculatePoints(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidTransactionAmountException("Transaction amount must not be null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidTransactionAmountException(
                    "Transaction amount must not be negative. Provided: " + amount);
        }

        long dollars = amount.longValue();

        if (dollars > 100) {
            return 2L * (dollars - 100) + 50L;
        } else if (dollars > 50) {
            return dollars - 50L;
        }
        return 0L;
    }
}
