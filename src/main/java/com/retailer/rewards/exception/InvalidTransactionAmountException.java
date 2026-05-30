package com.retailer.rewards.exception;

/**
 * Exception thrown when a transaction amount fails validation —
 * for example, when the amount is {@code null} or a negative value.
 *
 * <p>This is a runtime exception. It is caught by
 * {@link GlobalExceptionHandler} and translated into a 400 Bad Request
 * HTTP response.</p>
 */
public class InvalidTransactionAmountException extends RuntimeException {

    /**
     * Constructs a new exception with a descriptive validation message.
     *
     * @param message a human-readable description of why the amount is invalid
     */
    public InvalidTransactionAmountException(String message) {
        super(message);
    }
}
