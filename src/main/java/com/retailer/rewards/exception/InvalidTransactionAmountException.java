package com.retailer.rewards.exception;

/**
 * Thrown when a transaction amount is null or negative.
 * Mapped to 400 Bad Request by GlobalExceptionHandler.
 */
public class InvalidTransactionAmountException extends RuntimeException {

    public InvalidTransactionAmountException(String message) {
        super(message);
    }
}
