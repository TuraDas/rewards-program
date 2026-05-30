package com.retailer.rewards.exception;

import com.retailer.rewards.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralized exception handler for all controllers in the Rewards API.
 *
 * <p>Intercepts exceptions thrown during request processing and converts
 * them into structured {@link ErrorResponse} payloads with appropriate
 * HTTP status codes, keeping exception-handling logic out of the controllers
 * themselves.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles the case where a customer ID has no associated transactions.
     *
     * @param ex the exception containing the unresolvable customer ID
     * @return 404 Not Found with a descriptive error body
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFound(CustomerNotFoundException ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles requests that contain a null or negative transaction amount.
     *
     * @param ex the exception with the validation failure message
     * @return 400 Bad Request with a descriptive error body
     */
    @ExceptionHandler(InvalidTransactionAmountException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAmount(InvalidTransactionAmountException ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Catch-all handler for any unhandled exception to prevent raw stack
     * traces from leaking to API consumers.
     *
     * @param ex the unexpected exception
     * @return 500 Internal Server Error with a generic message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "An unexpected error occurred. Please try again later."
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
