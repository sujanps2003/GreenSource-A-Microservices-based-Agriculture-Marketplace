package com.vilt.tapti.exceptions;

/**
 * Custom exception to be thrown when an order is not found in the database.
 * This extends RuntimeException, so it's an unchecked exception.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * Constructor for OrderNotFoundException.
     * @param message The detail message explaining the reason for the exception.
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
}

