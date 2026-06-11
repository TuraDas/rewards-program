package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RewardsServiceImpl.
 * The repository is mocked with Mockito — no database or Spring context needed.
 * The points formula itself is tested separately in RewardsCalculatorTest.
 */
@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    private RewardsServiceImpl rewardsService;

    private Transaction txnAliceM2_120;
    private Transaction txnAliceM2_80;
    private Transaction txnAliceM1_200;
    private Transaction txnBobM2_130;
    private Transaction txnBobM1_90;
    private Transaction txnCarolM1_100;
    private Transaction txnDavidM2_250;
    private Transaction txnEveM_30;
    private Transaction txnFrankM2_51;
    private Transaction txnFrankM2_100;
    private Transaction txnFrankM2_101;

    @BeforeEach
    void setUp() {
        rewardsService = new RewardsServiceImpl(transactionRepository, 3);

        txnAliceM2_120 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.now().minusMonths(2), new BigDecimal("120.00"));
        txnAliceM2_80 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.now().minusMonths(2), new BigDecimal("80.00"));
        txnAliceM1_200 = new Transaction("CUST001", "Alice Johnson",
                LocalDate.now().minusMonths(1), new BigDecimal("200.00"));
        txnBobM2_130 = new Transaction("CUST002", "Bob Smith",
                LocalDate.now().minusMonths(2), new BigDecimal("130.00"));
        txnBobM1_90 = new Transaction("CUST002", "Bob Smith",
                LocalDate.now().minusMonths(1), new BigDecimal("90.00"));
        txnCarolM1_100 = new Transaction("CUST003", "Carol Williams",
                LocalDate.now().minusMonths(1), new BigDecimal("100.00"));
        txnDavidM2_250 = new Transaction("CUST004", "David Brown",
                LocalDate.now().minusMonths(2), new BigDecimal("250.00"));
        txnEveM_30 = new Transaction("CUST005", "Eve Adams",
                LocalDate.now(), new BigDecimal("30.00"));
        txnFrankM2_51 = new Transaction("CUST006", "Frank Miller",
                LocalDate.now().minusMonths(2), new BigDecimal("51.00"));
        txnFrankM2_100 = new Transaction("CUST006", "Frank Miller",
                LocalDate.now().minusMonths(2), new BigDecimal("100.00"));
        txnFrankM2_101 = new Transaction("CUST006", "Frank Miller",
                LocalDate.now().minusMonths(2), new BigDecimal("101.00"));
    }

    @Test
    void getCustomerRewards_unknownCustomerId_throwsCustomerNotFoundException() {
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("UNKNOWN"), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        assertThrows(CustomerNotFoundException.class,
                () -> rewardsService.getCustomerRewards("UNKNOWN"));
    }

    @Test
    void getCustomerRewards_validCustomer_returnsSummaryWithCorrectTotalAndName() {
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST001"), any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM2_120, txnAliceM2_80, txnAliceM1_200));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        assertEquals("CUST001", summary.getCustomerId());
        assertEquals("Alice Johnson", summary.getCustomerName());
        // M-2: $120->90pts + $80->30pts = 120, M-1: $200->250pts -> total 370
        assertEquals(370L, summary.getTotalPoints());
    }

    @Test
    void getCustomerRewards_twoTransactionsSameMonth_pointsAreSummedIntoBucket() {
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST001"), any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM2_120, txnAliceM2_80, txnAliceM1_200));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        String twoMonthsAgo = txnAliceM2_120.getTransactionDate().toString().substring(0, 7);
        String lastMonth = txnAliceM1_200.getTransactionDate().toString().substring(0, 7);

        assertEquals(120L, summary.getMonthlyPoints().get(twoMonthsAgo).longValue());
        assertEquals(250L, summary.getMonthlyPoints().get(lastMonth).longValue());
        assertEquals(2, summary.getMonthlyPoints().size());
    }

    @Test
    void getCustomerRewards_transactionBelowFiftyDollars_bucketShowsZeroPoints() {
        Transaction lowAmountTxn = new Transaction("CUST005", "Eve Adams",
                LocalDate.now(), new BigDecimal("30.00"));
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST005"), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(lowAmountTxn));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST005");

        assertEquals(0L, summary.getTotalPoints());
    }

    @Test
    void getCustomerRewards_allTransactionsAtOrBelowThreshold_totalPointsAreZero() {
        Transaction txn30 = new Transaction("CUST005", "Eve Adams",
                LocalDate.now().minusMonths(2), new BigDecimal("30.00"));
        Transaction txn45 = new Transaction("CUST005", "Eve Adams",
                LocalDate.now().minusMonths(1), new BigDecimal("45.00"));
        Transaction txn50 = new Transaction("CUST005", "Eve Adams",
                LocalDate.now(), new BigDecimal("50.00"));
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST005"), any(LocalDate.class)))
                .thenReturn(Arrays.asList(txn30, txn45, txn50));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST005");

        assertEquals(0L, summary.getTotalPoints());
        assertEquals(3, summary.getMonthlyPoints().size());
        summary.getMonthlyPoints().values().forEach(pts -> assertEquals(0L, pts.longValue()));
    }

    @Test
    void getCustomerRewards_transactionsInSingleMonthOnly_monthlyMapHasSingleEntry() {
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST006"), any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnFrankM2_51, txnFrankM2_100, txnFrankM2_101));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST006");

        assertEquals(1, summary.getMonthlyPoints().size());
        // $51->1pt + $100->50pts + $101->52pts = 103pts
        assertEquals(103L, summary.getTotalPoints());
    }

    @Test
    void getCustomerRewards_monthKeysAreChronologicallyOrdered() {
        when(transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                eq("CUST001"), any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM1_200, txnAliceM2_120, txnAliceM2_80));

        CustomerRewardSummary summary = rewardsService.getCustomerRewards("CUST001");

        List<String> keys = new ArrayList<>(summary.getMonthlyPoints().keySet());
        assertTrue(keys.get(0).compareTo(keys.get(1)) < 0,
                "Month keys must be in ascending (oldest-first) order");
    }

    @Test
    void getAllCustomerRewards_returnsOneEntryPerDistinctCustomer() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM2_120, txnAliceM2_80,
                        txnBobM2_130, txnBobM1_90));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(2, summaries.size());
    }

    @Test
    void getAllCustomerRewards_emptyRepository_returnsEmptyList() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertNotNull(summaries);
        assertTrue(summaries.isEmpty());
    }

    @Test
    void getAllCustomerRewards_pointTotalsAreCorrectPerCustomer() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM2_120, txnAliceM2_80,
                        txnBobM2_130, txnBobM1_90));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        CustomerRewardSummary alice = summaries.stream()
                .filter(s -> "CUST001".equals(s.getCustomerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Alice not found"));
        CustomerRewardSummary bob = summaries.stream()
                .filter(s -> "CUST002".equals(s.getCustomerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Bob not found"));

        assertEquals(120L, alice.getTotalPoints()); // $120->90 + $80->30
        assertEquals(150L, bob.getTotalPoints());   // $130->110 + $90->40
    }

    @Test
    void getAllCustomerRewards_resultsSortedByCustomerIdAscending() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnDavidM2_250, txnCarolM1_100,
                        txnBobM2_130, txnAliceM2_120));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(4, summaries.size());
        assertEquals("CUST001", summaries.get(0).getCustomerId());
        assertEquals("CUST002", summaries.get(1).getCustomerId());
        assertEquals("CUST003", summaries.get(2).getCustomerId());
        assertEquals("CUST004", summaries.get(3).getCustomerId());
    }

    @Test
    void getAllCustomerRewards_customerWithAllZeroPointTransactions_includedWithZeroTotal() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnAliceM2_120, txnEveM_30));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(2, summaries.size());
        CustomerRewardSummary eve = summaries.stream()
                .filter(s -> "CUST005".equals(s.getCustomerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Eve not found"));
        assertEquals(0L, eve.getTotalPoints());
    }

    @Test
    void getAllCustomerRewards_customerWithBoundaryValueTransactions_returnsCorrectTotal() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(txnFrankM2_51, txnFrankM2_100, txnFrankM2_101));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(1, summaries.size());
        assertEquals(103L, summaries.get(0).getTotalPoints()); // $51->1 + $100->50 + $101->52
    }

    @Test
    void getAllCustomerRewards_multipleCustomersMultipleTransactions_correctTotals() {
        when(transactionRepository.findByTransactionDateGreaterThanEqual(any(LocalDate.class)))
                .thenReturn(Arrays.asList(
                        txnAliceM2_120, txnAliceM2_80, txnAliceM1_200,
                        txnBobM2_130, txnBobM1_90,
                        txnCarolM1_100,
                        txnDavidM2_250));

        List<CustomerRewardSummary> summaries = rewardsService.getAllCustomerRewards();

        assertEquals(4, summaries.size());
        assertEquals(370L, summaries.get(0).getTotalPoints()); // Alice
        assertEquals(150L, summaries.get(1).getTotalPoints()); // Bob
        assertEquals(50L,  summaries.get(2).getTotalPoints()); // Carol
        assertEquals(350L, summaries.get(3).getTotalPoints()); // David
    }
}
