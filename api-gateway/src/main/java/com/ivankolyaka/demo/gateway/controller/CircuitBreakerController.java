package com.ivankolyaka.demo.gateway.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Контролер для моніторингу та управління Circuit Breaker'ами.
 * Надає інформацію про стан відмовостійкості мікросервісів
 */
@RestController
@RequestMapping("/api/circuit-breaker")
@RequiredArgsConstructor
@Slf4j
public class CircuitBreakerController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    /**
     * Отримання стану всіх Circuit Breaker'ів
     * Доступно для користувачів з роллю mngr_role
     */
    @GetMapping("/status")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, Object>> getAllCircuitBreakersStatus() {
        log.info("Request to get all circuit breakers status");

        Map<String, Object> status = new HashMap<>();
        status.put("timestamp", Instant.now().toString());
        status.put("circuitBreakers", new HashMap<String, Object>());

        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
            Map<String, Object> cbStatus = getCircuitBreakerDetails(cb);
            ((Map<String, Object>) status.get("circuitBreakers")).put(cb.getName(), cbStatus);
        });

        return ResponseEntity.ok(status);
    }

    /**
     * Отримання стану конкретного Circuit Breaker'а
     */
    @GetMapping("/status/{name}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, Object>> getCircuitBreakerStatus(@PathVariable String name) {
        log.info("Request to get circuit breaker status for: {}", name);

        try {
            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(name);
            Map<String, Object> status = getCircuitBreakerDetails(circuitBreaker);
            status.put("timestamp", Instant.now().toString());

            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Circuit breaker not found: {}", name);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Примусове відкриття Circuit Breaker'а (для тестування)
     */
    @PostMapping("/force-open/{name}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, String>> forceOpenCircuitBreaker(@PathVariable String name) {
        log.warn("Force opening circuit breaker: {}", name);

        try {
            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(name);
            circuitBreaker.transitionToOpenState();

            return ResponseEntity.ok(Map.of(
                "message", "Circuit breaker " + name + " forced to OPEN state",
                "name", name,
                "state", circuitBreaker.getState().toString(),
                "timestamp", Instant.now().toString()
            ));
        } catch (Exception e) {
            log.error("Failed to force open circuit breaker: {}", name, e);
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Circuit breaker not found: " + name,
                "timestamp", Instant.now().toString()
            ));
        }
    }

    /**
     * Примусове закриття Circuit Breaker'а (відновлення)
     */
    @PostMapping("/force-close/{name}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, String>> forceCloseCircuitBreaker(@PathVariable String name) {
        log.info("Force closing circuit breaker: {}", name);

        try {
            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(name);
            circuitBreaker.transitionToClosedState();

            return ResponseEntity.ok(Map.of(
                "message", "Circuit breaker " + name + " forced to CLOSED state",
                "name", name,
                "state", circuitBreaker.getState().toString(),
                "timestamp", Instant.now().toString()
            ));
        } catch (Exception e) {
            log.error("Failed to force close circuit breaker: {}", name, e);
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Circuit breaker not found: " + name,
                "timestamp", Instant.now().toString()
            ));
        }
    }

    /**
     * Скидання метрик Circuit Breaker'а
     */
    @PostMapping("/reset/{name}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, String>> resetCircuitBreaker(@PathVariable String name) {
        log.info("Resetting circuit breaker metrics: {}", name);

        try {
            CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(name);
            circuitBreaker.reset();

            return ResponseEntity.ok(Map.of(
                "message", "Circuit breaker " + name + " metrics reset successfully",
                "name", name,
                "state", circuitBreaker.getState().toString(),
                "timestamp", Instant.now().toString()
            ));
        } catch (Exception e) {
            log.error("Failed to reset circuit breaker: {}", name, e);
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Circuit breaker not found: " + name,
                "timestamp", Instant.now().toString()
            ));
        }
    }

    /**
     * Допоміжний метод для отримання детальної інформації про Circuit Breaker
     */
    private Map<String, Object> getCircuitBreakerDetails(CircuitBreaker circuitBreaker) {
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

        Map<String, Object> details = new HashMap<>();
        details.put("name", circuitBreaker.getName());
        details.put("state", circuitBreaker.getState().toString());
        details.put("failureRate", metrics.getFailureRate());
        details.put("numberOfCalls", metrics.getNumberOfBufferedCalls());
        details.put("numberOfFailedCalls", metrics.getNumberOfFailedCalls());
        details.put("numberOfSuccessfulCalls", metrics.getNumberOfSuccessfulCalls());
        details.put("numberOfSlowCalls", metrics.getNumberOfSlowCalls());
        details.put("slowCallRate", metrics.getSlowCallRate());

        return details;
    }
}
