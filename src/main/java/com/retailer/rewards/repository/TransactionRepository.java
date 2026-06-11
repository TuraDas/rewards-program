package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Transaction entities.
 * Provides date-range queries used by the rewards calculation service.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByTransactionDateGreaterThanEqual(LocalDate startDate);

    List<Transaction> findByCustomerIdAndTransactionDateGreaterThanEqual(
            String customerId, LocalDate startDate);
}
