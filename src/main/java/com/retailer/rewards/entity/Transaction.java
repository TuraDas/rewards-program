package com.retailer.rewards.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA entity representing a single customer purchase transaction.
 *
 * <p>Each transaction records the customer identifier, the customer's display
 * name, the date of the purchase, and the purchase amount in USD. Reward
 * points are not stored here; they are computed on demand by the service
 * layer from the {@code amount} field.</p>
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /**
     * Default no-argument constructor required by JPA.
     */
    public Transaction() {
    }

    /**
     * Convenience constructor for creating a fully populated transaction.
     *
     * @param customerId      the unique customer identifier
     * @param customerName    the customer's display name
     * @param transactionDate the date the purchase was made
     * @param amount          the purchase amount in USD
     */
    public Transaction(String customerId, String customerName,
                       LocalDate transactionDate, BigDecimal amount) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.transactionDate = transactionDate;
        this.amount = amount;
    }

    /**
     * Returns the auto-generated primary key of this transaction.
     *
     * @return the transaction ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the unique identifier of the customer who made this purchase.
     *
     * @return the customer ID
     */
    public String getCustomerId() {
        return customerId;
    }

    /**
     * Sets the customer identifier.
     *
     * @param customerId the unique customer identifier
     */
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the display name of the customer.
     *
     * @return the customer's full name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Sets the customer's display name.
     *
     * @param customerName the customer's full name
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Returns the date on which the purchase was made.
     *
     * @return the transaction date
     */
    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    /**
     * Sets the date on which the purchase was made.
     *
     * @param transactionDate the transaction date
     */
    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    /**
     * Returns the purchase amount in USD.
     *
     * @return the transaction amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the purchase amount in USD.
     *
     * @param amount the transaction amount
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
