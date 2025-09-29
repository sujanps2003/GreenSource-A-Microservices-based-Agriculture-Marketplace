package com.vilt.tapti.exceptions;

// This exception is for business logic violations, like trying to modify a completed order.
public class InvalidOrderRequestException extends RuntimeException {
    public InvalidOrderRequestException(String message) {
        super(message);
    }
}
