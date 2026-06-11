package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.util.RewardsCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of RewardsService.
 * Fetches transactions within the rolling calculation window and aggregates
 * reward points per customer per month.
 */
@Service
public class RewardsServiceImpl implements RewardsService {

    private static final Logger logger = LoggerFactory.getLogger(RewardsServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final int calculationMonths;

    @Autowired
    public RewardsServiceImpl(TransactionRepository transactionRepository,
                               @Value("${rewards.calculation.months}") int calculationMonths) {
        this.transactionRepository = transactionRepository;
        this.calculationMonths = calculationMonths;
    }

    @Override
    public List<CustomerRewardSummary> getAllCustomerRewards() {
        LocalDate windowStart = getWindowStartDate();
        logger.info("Fetching all customer rewards from {}", windowStart);

        List<Transaction> transactions =
                transactionRepository.findByTransactionDateGreaterThanEqual(windowStart);

        Map<String, List<Transaction>> byCustomer = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCustomerId));

        return byCustomer.entrySet().stream()
                .map(entry -> buildSummary(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CustomerRewardSummary::getCustomerId))
                .collect(Collectors.toList());
    }

    @Override
    public CustomerRewardSummary getCustomerRewards(String customerId) {
        LocalDate windowStart = getWindowStartDate();
        logger.info("Fetching rewards for customer {} from {}", customerId, windowStart);

        List<Transaction> transactions =
                transactionRepository.findByCustomerIdAndTransactionDateGreaterThanEqual(
                        customerId, windowStart);

        if (transactions.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }
        return buildSummary(customerId, transactions);
    }

    private CustomerRewardSummary buildSummary(String customerId, List<Transaction> transactions) {
        String customerName = transactions.get(0).getCustomerName();

        Map<String, Long> monthlyPoints = transactions.stream()
                .collect(Collectors.groupingBy(
                        txn -> YearMonth.from(txn.getTransactionDate()).toString(),
                        Collectors.summingLong(txn -> RewardsCalculator.calculatePoints(txn.getAmount()))
                ));

        long totalPoints = monthlyPoints.values().stream()
                .mapToLong(Long::longValue)
                .sum();

        return new CustomerRewardSummary(customerId, customerName, monthlyPoints, totalPoints);
    }

    // Returns the first day of the oldest month in the calculation window.
    // e.g. with calculationMonths=3 and current month June → returns April 1
    private LocalDate getWindowStartDate() {
        return LocalDate.now().withDayOfMonth(1).minusMonths(calculationMonths - 1);
    }
}
