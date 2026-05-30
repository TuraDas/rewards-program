package com.retailer.rewards.service;

import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidTransactionAmountException;
import com.retailer.rewards.model.CustomerRewardSummary;
import com.retailer.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RewardsServiceImpl}.
 *
 * <p>The repository is mocked with Mockito so tests run without a database.
 * Covers the full rewards formula, boundary values, fractional-dollar
 * truncation, null/negative inputs, and correct aggregation of monthly
 * and total points across multiple customers.</p>
 */
@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private RewardsServiceImpl rewardsService;

    private Transaction txnAliceJan120;
    private Transaction txnAliceJan80;
    private Transaction txnAliceFeb200;
    private Transaction txnBobJan130;
    private Transaction txnBobFeb90;

    /**
     * Sets up reusable transaction fixtures shared across multiple tests.
     */
    @BeforeEach
    void setUp() {
        txnAliceJan120 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.of(2024, 1, 5), new BigDecimal("120.00"));
        txnAliceJan80 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.of(2024, 1, 18), new BigDecimal("80.00"));
        txnAliceFeb200 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.of(2024, 2, 3), new BigDecimal("200.00"));
        txnBobJan130 = new Transaction("CUST002", "Bob Smith",
                LocalDate.of(2024, 1, 8), new BigDecimal("130.00"));
        txnBobFeb90 = new Transaction("CUST002", "Bob Smith",
                LocalDate.of(2024, 2, 14), new BigDecimal("90.00"));
    }

    // ── calculatePoints: formula correctness ─────────────────────────────────

    /**
     * $0 spend is below the $50 threshold and earns 0 points.
     */
    @Test
    void calculatePoints_zeroDollars_returnsZero() {
        assertEquals(0L, rewardsService.calculatePoints(new BigDecimal("0.00")));
    }

    /**
     * Exactly $50 is not "over $50", so 0 points are earned.
     */
    @Test
    void calculatePoints_exactlyFiftyDollars_returnsZero() {
        assertEquals(0L, rewardsService.calculatePoints(new BigDecimal("50.00")));
    }

    /**
     * $50.99 truncates to $50 (whole dollars only), which earns 0 points.
     */
    @Test
    void calculatePoints_fiftyDollarsAndNinetyNineCents_returnsZero() {
        assertEquals(0L, rewardsService.calculatePoints(new BigDecimal("50.99")));
    }

    /**
     * $51 is 1 dollar over $50, earning 1 point.
     */
    @Test
    void calculatePoints_fiftyOneDollars_returnsOnePoint() {
        assertEquals(1L, rewardsService.calculatePoints(new BigDecimal("51.00")));
    }

    /**
     * $70 is 20 dollars over $50, earning 20 points.
     */
    @Test
    void calculatePoints_seventyDollars_returnsTwentyPoints() {
        assertEquals(20L, rewardsService.calculatePoints(new BigDecimal("70.00")));
    }

    /**
     * $100 is 50 dollars over $50, earning 50 points (upper boundary of 1-pt tier).
     */
    @Test
    void calculatePoints_exactlyHundredDollars_returnsFiftyPoints() {
        assertEquals(50L, rewardsService.calculatePoints(new BigDecimal("100.00")));
    }

    /**
     * $100.75 truncates to $100, which is 50 points — cents do not affect the calculation.
     */
    @Test
    void calculatePoints_hundredDollarsAndSeventyCents_returnsFiftyPoints() {
        assertEquals(50L, rewardsService.calculatePoints(new BigDecimal("100.75")));
    }

    /**
     * $120 earns 2*(120-100) + 50 = 90 points (the worked example from the spec).
     */
    @Test
    void calculatePoints_hundredTwentyDollars_returnsNinetyPoints() {
        assertEquals(90L, rewardsService.calculatePoints(new BigDecimal("120.00")));
    }

    /**
     * $150 earns 2*(150-100) + 50 = 150 points.
     */
    @Test
    void calculatePoints_hundredFiftyDollars_returnsOneFiftyPoints() {
        assertEquals(150L, rewardsService.calculatePoints(new BigDecimal("150.00")));
    }

    /**
     * $250 earns 2*(250-100) + 50 = 350 points.
     */
    @Test
    void calculatePoints_twoHundredFiftyDollars_returnsThreeFiftyPoints() {
        assertEquals(350L, rewardsService.calculatePoints(new BigDecimal("250.00")));
    }

    // ── calculatePoints: invalid input ────────────────────────────────────────

    /**
     * A negative amount is not valid and must throw an exception.
     */
    @Test
    void calculatePoints_negativeAmount_throwsInvalidTransactionAmountException() {
        assertThrows(InvalidTransactionAmountException.class,
                () -> rewardsService.calculatePoints(new BigDecimal("-10.00")));
    }

    /**
     * A null amount must throw an exception rather than a NullPointerException.
     */
    @Test
    void calculatePoints_nullAmount_throwsInvalidTransactionAmountException() {
        assertThrows(InvalidTransactionAmountException.class,
                () -> rewardsService.calculatePoints(null));
    }

    // ── getCustomerRewards ────────────────────────────────────────────────────

    /**
     * Requesting rewards for a customer ID with no transactions must
     * throw {@link CustomerNotFoundException}.
     */
    @Test
    void getCustomerRewards_unknownCustomerId_throwsCustomerNotFoundException() {
        when(transactionRepository.findByCustomerId("UNKNOWN"))
                .thenReturn(Collections.emptyList());

        assertThrows(CustomerNotFoundException.class,
                () -> rewardsService.getCustomerRewards("UNKNOWN"));
    }

    /**
     * A valid customer with transactions across two months should return a
     * summary with the correct total and per-month breakdown.
     */
    @Test
    void getCustomerRewards_validCustomer_returnsSummaryWithCorrectTotal() {
        when(transactionRepository.findByCustomerId("CUST001"))
                .thenReturn(Arrays.asList(txnAliceJan120, txnAliceJan80, txnAliceFeb200));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        assertEquals("CUST001", summary.getCustomerId());
        assertEquals("Alice Johnson", summary.getCustomerName());
        // Jan: 90+30=120, Feb: 250 → total=370
        assertEquals(370L, summary.getTotalPoints());
    }

    /**
     * Two transactions in the same month must have their points summed
     * into a single monthly entry.
     */
    @Test
    void getCustomerRewards_twoTransactionsSameMonth_pointsAreSummed() {
        when(transactionRepository.findByCustomerId("CUST001"))
                .thenReturn(Arrays.asList(txnAliceJan120, txnAliceJan80, txnAliceFeb200));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        // Jan: $120→90 + $80→30 = 120 combined
        assertEquals(120L, summary.getMonthlyPoints().get("2024-01").longValue());
        assertEquals(250L, summary.getMonthlyPoints().get("2024-02").longValue());
        assertEquals(2, summary.getMonthlyPoints().size());
    }

    /**
     * A transaction with an amount at or below $50 contributes 0 points;
     * the month should still appear in the summary with 0.
     */
    @Test
    void getCustomerRewards_transactionBelowFiftyDollars_monthShowsZeroPoints() {
        Transaction lowTxn = new Transaction("CUST005", "Eve Adams",
                LocalDate.of(2024, 1, 10), new BigDecimal("30.00"));
        when(transactionRepository.findByCustomerId("CUST005"))
                .thenReturn(Collections.singletonList(lowTxn));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST005");

        assertEquals(0L, summary.getTotalPoints());
        assertEquals(0L, summary.getMonthlyPoints().get("2024-01").longValue());
    }

    /**
     * Months in the summary must be keyed in {@code YYYY-MM} format and
     * appear in chronological (ascending) order.
     */
    @Test
    void getCustomerRewards_monthKeysAreChronologicallyOrdered() {
        when(transactionRepository.findByCustomerId("CUST001"))
                .thenReturn(Arrays.asList(txnAliceJan120, txnAliceFeb200, txnAliceJan80));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        List<String> keys = new java.util.ArrayList<>(summary.getMonthlyPoints().keySet());
        assertEquals("2024-01", keys.get(0));
        assertEquals("2024-02", keys.get(1));
    }

    // ── getAllCustomerRewards ─────────────────────────────────────────────────

    /**
     * All distinct customers present in the transaction table must each
     * appear exactly once in the result list.
     */
    @Test
    void getAllCustomerRewards_returnsOneEntryPerDistinctCustomer() {
        when(transactionRepository.findAll())
                .thenReturn(Arrays.asList(txnAliceJan120, txnAliceJan80,
                        txnBobJan130, txnBobFeb90));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(2, summaries.size());
    }

    /**
     * When the transaction table is empty, the result should be an empty list,
     * not null and not an exception.
     */
    @Test
    void getAllCustomerRewards_emptyRepository_returnsEmptyList() {
        when(transactionRepository.findAll()).thenReturn(Collections.emptyList());

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertNotNull(summaries);
        assertTrue(summaries.isEmpty());
    }

    /**
     * Point totals for each customer in the all-customers response must
     * reflect the sum of all their transactions across all months.
     */
    @Test
    void getAllCustomerRewards_pointTotalsAreCorrectPerCustomer() {
        when(transactionRepository.findAll())
                .thenReturn(Arrays.asList(txnAliceJan120, txnAliceJan80,
                        txnBobJan130, txnBobFeb90));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        CustomerRewardSummary alice = summaries.stream()
                .filter(s -> "CUST001".equals(s.getCustomerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Alice not found"));

        CustomerRewardSummary bob = summaries.stream()
                .filter(s -> "CUST002".equals(s.getCustomerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Bob not found"));

        // Alice: $120→90, $80→30 = 120 total
        assertEquals(120L, alice.getTotalPoints());
        // Bob: $130→110, $90→40 = 150 total
        assertEquals(150L, bob.getTotalPoints());
    }
}
