package com.retailer.rewards.exception;

/**
 * Exception thrown when a requested customer ID has no associated
 * transactions in the system.
 *
 * <p>This is a runtime exception. It is caught by
 * {@link GlobalExceptionHandler} and translated into a 404 Not Found
 * HTTP response.</p>
 */
public class CustomerNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with a descriptive message that includes
     * the customer ID that could not be resolved.
     *
     * @param customerId the customer identifier that was not found
     */
    public CustomerNotFoundException(String customerId) {
        super("No transactions found for customer with ID: " + customerId);
    }
}
