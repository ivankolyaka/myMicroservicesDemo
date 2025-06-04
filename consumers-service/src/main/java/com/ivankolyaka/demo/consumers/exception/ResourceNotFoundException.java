package com.ivankolyaka.demo.consumers.exception;

/**
 * Exception для випадків коли ресурс не знайдено
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

