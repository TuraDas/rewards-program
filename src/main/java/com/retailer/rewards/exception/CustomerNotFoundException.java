package com.retailer.rewards.exception;

/**
 * Thrown when no transactions are found for a requested customer ID.
 * Mapped to 404 Not Found by GlobalExceptionHandler.
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String customerId) {
        super("No transactions found for customer with ID: " + customerId);
    }
}
