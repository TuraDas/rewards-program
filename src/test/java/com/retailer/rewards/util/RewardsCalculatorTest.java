package com.retailer.rewards.util;

import com.retailer.rewards.exception.InvalidTransactionAmountException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for RewardsCalculator.
 * Covers all three tiers, boundary values, fractional amounts, and input validation.
 */
class RewardsCalculatorTest {

    @Test
    void calculatePoints_zeroDollars_returnsZero() {
        assertEquals(0L, RewardsCalculator.calculatePoints(new BigDecimal("0.00")));
    }

    @Test
    void calculatePoints_exactlyFiftyDollars_returnsZero() {
        assertEquals(0L, RewardsCalculator.calculatePoints(new BigDecimal("50.00")));
    }

    @Test
    void calculatePoints_fiftyDollarsAndNinetyNineCents_returnsZero() {
        // $50.99 truncates to $50 — still 0 points
        assertEquals(0L, RewardsCalculator.calculatePoints(new BigDecimal("50.99")));
    }

    @Test
    void calculatePoints_fiftyOneDollars_returnsOnePoint() {
        assertEquals(1L, RewardsCalculator.calculatePoints(new BigDecimal("51.00")));
    }

    @Test
    void calculatePoints_seventyDollars_returnsTwentyPoints() {
        assertEquals(20L, RewardsCalculator.calculatePoints(new BigDecimal("70.00")));
    }

    @Test
    void calculatePoints_exactlyHundredDollars_returnsFiftyPoints() {
        assertEquals(50L, RewardsCalculator.calculatePoints(new BigDecimal("100.00")));
    }

    @Test
    void calculatePoints_hundredDollarsAndSeventyCents_returnsFiftyPoints() {
        // $100.70 truncates to $100 — 50 points, not yet in the >$100 tier
        assertEquals(50L, RewardsCalculator.calculatePoints(new BigDecimal("100.70")));
    }

    @Test
    void calculatePoints_hundredOneDollars_returnsFiftyTwoPoints() {
        // 2*(101-100) + 50 = 52
        assertEquals(52L, RewardsCalculator.calculatePoints(new BigDecimal("101.00")));
    }

    @Test
    void calculatePoints_hundredTwentyDollars_returnsNinetyPoints() {
        // 2*(120-100) + 50 = 90
        assertEquals(90L, RewardsCalculator.calculatePoints(new BigDecimal("120.00")));
    }

    @Test
    void calculatePoints_fractionalDollarsAboveHundred_centsIgnoredInCalculation() {
        // $120.75 truncates to $120 — same result as $120.00
        assertEquals(90L, RewardsCalculator.calculatePoints(new BigDecimal("120.75")));
    }

    @Test
    void calculatePoints_hundredFiftyDollars_returnsOneFiftyPoints() {
        // 2*(150-100) + 50 = 150
        assertEquals(150L, RewardsCalculator.calculatePoints(new BigDecimal("150.00")));
    }

    @Test
    void calculatePoints_twoHundredFiftyDollars_returnsThreeFiftyPoints() {
        // 2*(250-100) + 50 = 350
        assertEquals(350L, RewardsCalculator.calculatePoints(new BigDecimal("250.00")));
    }

    @Test
    void calculatePoints_nullAmount_throwsInvalidTransactionAmountException() {
        assertThrows(InvalidTransactionAmountException.class,
                () -> RewardsCalculator.calculatePoints(null));
    }

    @Test
    void calculatePoints_negativeAmount_throwsInvalidTransactionAmountException() {
        assertThrows(InvalidTransactionAmountException.class,
                () -> RewardsCalculator.calculatePoints(new BigDecimal("-0.01")));
    }

    @Test
    void calculatePoints_largeNegativeAmount_throwsInvalidTransactionAmountException() {
        assertThrows(InvalidTransactionAmountException.class,
                () -> RewardsCalculator.calculatePoints(new BigDecimal("-999.99")));
    }
}
