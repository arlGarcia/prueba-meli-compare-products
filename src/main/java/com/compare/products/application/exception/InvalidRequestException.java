package com.compare.products.application.exception;

/**
 * Thrown by the application layer when the caller provides invalid parameters.
 * The interface layer maps this to HTTP 400.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
