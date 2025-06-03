package com.ivankolyaka.demo.products.exception;

/**
 * Exception для випадків коли ресурс не знайдено.
 * Мапиться на HTTP 404 статус
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

