package com.compare.products.application.exception;

/**
 * Thrown by the application layer when a requested product ID does not exist.
 * The interface layer maps this to HTTP 404.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
