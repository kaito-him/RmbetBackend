package com.example.demo;

import org.springframework.http.HttpStatus;

/**
 * Domain exception for all bet business-rule violations.
 * Carry an explicit HTTP status so the @ControllerAdvice can map it cleanly.
 */
public class BetOperationException extends RuntimeException {

    private final HttpStatus status;

    public BetOperationException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
