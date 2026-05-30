package com.retailer.rewards.model;

import java.time.LocalDateTime;

/**
 * Standardized error response body returned by the API whenever an
 * exception is handled by {@link com.retailer.rewards.exception.GlobalExceptionHandler}.
 *
 * <p>Includes the HTTP status code, a short error label, a human-readable
 * message, and the timestamp at which the error occurred.</p>
 */
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;

    /**
     * Constructs an error response, capturing the current timestamp automatically.
     *
     * @param status  the HTTP status code (e.g., 404, 400, 500)
     * @param error   a short label for the error type (e.g., "Not Found")
     * @param message a human-readable description of what went wrong
     */
    public ErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Returns the HTTP status code.
     *
     * @return the status code
     */
    public int getStatus() {
        return status;
    }

    /**
     * Returns the short error label.
     *
     * @return the error label
     */
    public String getError() {
        return error;
    }

    /**
     * Returns the human-readable error message.
     *
     * @return the error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the timestamp at which the error was generated.
     *
     * @return the error timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
