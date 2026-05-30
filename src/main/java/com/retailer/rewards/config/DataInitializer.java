package com.retailer.rewards.config;

import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Seeds the in-memory H2 database with sample transactions on application startup.
 *
 * <p>The dataset covers four customers across three calendar months
 * (January through March 2024). It is designed to exercise all three reward
 * tiers: purchases at or below $50 (0 points), between $50 and $100
 * (1 pt/dollar over $50), and above $100 (2 pts/dollar over $100 plus 50 pts).
 * Expected point totals are noted inline for easy verification.</p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final TransactionRepository transactionRepository;

    /**
     * Constructs the initializer with its required repository dependency.
     *
     * @param transactionRepository the repository used to persist sample data
     */
    @Autowired
    public DataInitializer(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Persists all sample transactions when the application context is ready.
     *
     * @param args command-line arguments (not used)
     */
    @Override
    public void run(String... args) {
        List<Transaction> transactions = Arrays.asList(

            // ── Alice Johnson (CUST001) ──────────────────────────────────────
            // Jan: $120 → 90 pts, $80 → 30 pts  = 120 pts
            // Feb: $200 → 250 pts, $50 → 0 pts  = 250 pts
            // Mar: $110 → 70 pts, $150 → 150 pts = 220 pts  |  Total: 590
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 1, 5),  new BigDecimal("120.00")),
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 1, 18), new BigDecimal("80.00")),
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 2, 3),  new BigDecimal("200.00")),
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 2, 22), new BigDecimal("50.00")),
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 3, 10), new BigDecimal("110.00")),
            new Transaction("CUST001", "Alice Johnson",
                    LocalDate.of(2024, 3, 27), new BigDecimal("150.00")),

            // ── Bob Smith (CUST002) ──────────────────────────────────────────
            // Jan: $45 → 0 pts,  $130 → 110 pts = 110 pts
            // Feb: $90 → 40 pts, $75 → 25 pts   = 65 pts
            // Mar: $160 → 170 pts               = 170 pts  |  Total: 345
            new Transaction("CUST002", "Bob Smith",
                    LocalDate.of(2024, 1, 8),  new BigDecimal("45.00")),
            new Transaction("CUST002", "Bob Smith",
                    LocalDate.of(2024, 1, 20), new BigDecimal("130.00")),
            new Transaction("CUST002", "Bob Smith",
                    LocalDate.of(2024, 2, 14), new BigDecimal("90.00")),
            new Transaction("CUST002", "Bob Smith",
                    LocalDate.of(2024, 2, 25), new BigDecimal("75.00")),
            new Transaction("CUST002", "Bob Smith",
                    LocalDate.of(2024, 3, 19), new BigDecimal("160.00")),

            // ── Carol Williams (CUST003) ─────────────────────────────────────
            // Jan: $55 → 5 pts                  = 5 pts
            // Feb: $100 → 50 pts, $200 → 250 pts = 300 pts
            // Mar: $30 → 0 pts,  $95 → 45 pts   = 45 pts   |  Total: 350
            new Transaction("CUST003", "Carol Williams",
                    LocalDate.of(2024, 1, 11), new BigDecimal("55.00")),
            new Transaction("CUST003", "Carol Williams",
                    LocalDate.of(2024, 2, 7),  new BigDecimal("100.00")),
            new Transaction("CUST003", "Carol Williams",
                    LocalDate.of(2024, 2, 19), new BigDecimal("200.00")),
            new Transaction("CUST003", "Carol Williams",
                    LocalDate.of(2024, 3, 4),  new BigDecimal("30.00")),
            new Transaction("CUST003", "Carol Williams",
                    LocalDate.of(2024, 3, 24), new BigDecimal("95.00")),

            // ── David Brown (CUST004) ────────────────────────────────────────
            // Jan: $250 → 350 pts               = 350 pts
            // Feb: $180 → 210 pts, $65 → 15 pts = 225 pts
            // Mar: $110 → 70 pts                = 70 pts   |  Total: 645
            new Transaction("CUST004", "David Brown",
                    LocalDate.of(2024, 1, 15), new BigDecimal("250.00")),
            new Transaction("CUST004", "David Brown",
                    LocalDate.of(2024, 2, 9),  new BigDecimal("180.00")),
            new Transaction("CUST004", "David Brown",
                    LocalDate.of(2024, 2, 28), new BigDecimal("65.00")),
            new Transaction("CUST004", "David Brown",
                    LocalDate.of(2024, 3, 14), new BigDecimal("110.00"))
        );

        transactionRepository.saveAll(transactions);
    }
}
