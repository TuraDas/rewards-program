package com.retailer.rewards.service;

import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidTransactionAmountException;
import com.retailer.rewards.model.CustomerRewardSummary;
import com.retailer.rewards.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link RewardsService}.
 *
 * <p>Retrieves transactions from the repository, groups them by customer and
 * calendar month using Java 8 Streams, and applies the rewards formula to
 * produce per-month and total point summaries. The set of months in every
 * response is derived entirely from transaction dates — no month values are
 * hardcoded.</p>
 */
@Service
public class RewardsServiceImpl implements RewardsService {

    private final TransactionRepository transactionRepository;

    /**
     * Constructs the service with its required repository dependency.
     *
     * @param transactionRepository the JPA repository used to load transactions
     */
    @Autowired
    public RewardsServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The implementation truncates the amount to whole dollars using
     * {@link BigDecimal#intValue()} before applying the tiered formula.</p>
     */
    @Override
    public long calculatePoints(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidTransactionAmountException(
                    "Transaction amount must not be null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidTransactionAmountException(
                    "Transaction amount must not be negative. Provided: " + amount);
        }

        int dollars = amount.intValue();

        if (dollars > 100) {
            return 2L * (dollars - 100) + 50L;
        } else if (dollars > 50) {
            return dollars - 50L;
        }
        return 0L;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CustomerRewardSummary> getAllCustomerRewards() {
        List<Transaction> all = transactionRepository.findAll();

        Map<String, List<Transaction>> byCustomer = all.stream()
                .collect(Collectors.groupingBy(Transaction::getCustomerId));

        return byCustomer.entrySet().stream()
                .map(entry -> buildSummary(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CustomerRewardSummary::getCustomerId))
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CustomerRewardSummary getCustomerRewards(String customerId) {
        List<Transaction> transactions = transactionRepository.findByCustomerId(customerId);
        if (transactions.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }
        return buildSummary(customerId, transactions);
    }

    /**
     * Assembles a {@link CustomerRewardSummary} from a customer's transaction list.
     *
     * <p>Transactions are grouped by {@link YearMonth}, reward points are summed
     * per month, and then a grand total is computed. The customer name is taken
     * from the first transaction in the list. The resulting monthly map is stored
     * in a {@link java.util.TreeMap} to guarantee chronological key ordering.</p>
     *
     * @param customerId   the customer's unique identifier
     * @param transactions the customer's full transaction history; must not be empty
     * @return the assembled reward summary for the customer
     */
    private CustomerRewardSummary buildSummary(String customerId, List<Transaction> transactions) {
        String customerName = transactions.get(0).getCustomerName();

        Map<String, Long> monthlyPoints = transactions.stream()
                .collect(Collectors.groupingBy(
                        txn -> YearMonth.from(txn.getTransactionDate()).toString(),
                        Collectors.summingLong(txn -> calculatePoints(txn.getAmount()))
                ));

        long totalPoints = monthlyPoints.values().stream()
                .mapToLong(Long::longValue)
                .sum();

        return new CustomerRewardSummary(customerId, customerName, monthlyPoints, totalPoints);
    }
}
