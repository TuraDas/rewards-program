package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Transaction} entities.
 *
 * <p>Provides standard CRUD operations inherited from {@link JpaRepository}
 * and a custom finder method that retrieves all transactions belonging to
 * a specific customer.</p>
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Retrieves all transactions associated with the given customer identifier.
     *
     * <p>Spring Data JPA derives the query automatically from the method name.
     * Returns an empty list (never {@code null}) if no transactions are found.</p>
     *
     * @param customerId the unique customer identifier to search for
     * @return a list of transactions for the customer; empty if none exist
     */
    List<Transaction> findByCustomerId(String customerId);
}
