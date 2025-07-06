package com.ivankolyaka.demo.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Fallback контролер для обробки випадків недоступності мікросервісів.
 * Спрацьовує коли Circuit Breaker переходить у стан OPEN
 */
@RestController
@RequestMapping("/fallback")
@Slf4j
public class FallbackController {

    /**
     * Fallback для Products Service
     * Повертає користувачу зрозуміле повідомлення про тимчасову недоступність
     */
    @RequestMapping("/products")
    public ResponseEntity<Map<String, Object>> productsFallback() {
        log.warn("Products Service fallback triggered - service is unavailable");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "error", "Products Service is temporarily unavailable",
                    "message", "Our products service is experiencing issues. Please try again in a few moments.",
                    "service", "products-service",
                    "timestamp", Instant.now().toString(),
                    "status", HttpStatus.SERVICE_UNAVAILABLE.value()
                ));
    }

    /**
     * Fallback для Consumers Service
     * Повертає користувачу зрозуміле повідомлення про тимчасову недоступність
     */
    @RequestMapping("/consumers")
    public ResponseEntity<Map<String, Object>> consumersFallback() {
        log.warn("Consumers Service fallback triggered - service is unavailable");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "error", "Consumers Service is temporarily unavailable",
                    "message", "Our consumers service is experiencing issues. Please try again in a few moments.",
                    "service", "consumers-service",
                    "timestamp", Instant.now().toString(),
                    "status", HttpStatus.SERVICE_UNAVAILABLE.value()
                ));
    }

    /**
     * Загальний fallback для невідомих сервісів
     */
    @RequestMapping("/default")
    public ResponseEntity<Map<String, Object>> defaultFallback() {
        log.warn("Default fallback triggered - unknown service unavailable");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "error", "Service temporarily unavailable",
                    "message", "The requested service is experiencing issues. Please try again later.",
                    "timestamp", Instant.now().toString(),
                    "status", HttpStatus.SERVICE_UNAVAILABLE.value()
                ));
    }
}
