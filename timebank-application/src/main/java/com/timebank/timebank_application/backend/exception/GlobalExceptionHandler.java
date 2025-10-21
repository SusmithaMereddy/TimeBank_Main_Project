package com.timebank.timebank_application.backend.exception;

import com.timebank.timebank_application.backend.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * A centralized exception handling component for the entire application.
 * It intercepts exceptions thrown from controllers and provides a consistent,
 * structured JSON error response.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // It is a best practice to include a logger for unexpected errors.
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles exceptions when a requested URL does not map to any controller endpoint.
     * This is the fix that ensures a proper 404 response is sent instead of a 500.
     *
     * @param ex The exception thrown by Spring MVC.
     * @param request The incoming HTTP request.
     * @return A ResponseEntity with a 404 Not Found status.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NoResourceFoundException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "The requested resource was not found at the path: " + request.getRequestURI(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles authentication failures, such as bad credentials during login.
     * It returns a 401 Unauthorized status, which is the correct response for a login failure.
     *
     * @param ex The exception thrown by Spring Security.
     * @param request The incoming HTTP request.
     * @return A ResponseEntity with a 401 Unauthorized status.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Invalid username or password.", // A clear, user-friendly message
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * This handler catches specific business logic exceptions that are thrown
     * intentionally from the service layer (e.g., "Offer not available").
     *
     * @param ex The exception, which contains the desired HTTP status and reason.
     * @param request The incoming HTTP request.
     * @return A ResponseEntity with the status and message from the original exception.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(ResponseStatusException ex, HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                ex.getStatusCode().value(),
                ex.getReason(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, ex.getStatusCode());
    }

    /**
     * This is the final catch-all for any other unexpected exceptions
     * (e.g., NullPointerException, database connection issues).
     * It prevents stack traces from being sent to the user and logs the error for developers.
     *
     * @param ex The unexpected exception.
     * @param request The incoming HTTP request.
     * @return A ResponseEntity with a 500 Internal Server Error status.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        // Logging the full exception is critical for debugging unexpected errors.
        logger.error("An unexpected internal server error occurred at path: {}", request.getRequestURI(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected internal server error occurred. Please contact support.",
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}