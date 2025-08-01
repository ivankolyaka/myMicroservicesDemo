package com.ivankolyaka.demo.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Тестовий контролер для перевірки CORS та доступності API Gateway
 */
@RestController
@RequestMapping("/api/test")
@Slf4j
public class TestController {

    /**
     * Публічний endpoint для тестування CORS
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "API Gateway працює",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    /**
     * Захищений endpoint для тестування автентифікації
     */
    @GetMapping("/protected")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<Map<String, String>> protectedEndpoint() {
        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Ви успішно автентифіковані",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }




    /**
     * Повертає інформацію про поточного користувача
     */
    @GetMapping("/user")
    public Mono<Map<String, Object>> user(Authentication authentication) {
        return Mono.just(authentication)
                .map(auth -> {
                    String username = auth.getName();
                    var authorities = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority) // лише для отримання назв ролей (інших авторизаційних даних не потрібно)
                            .collect(Collectors.toList());

                    return Map.of(
                            "username", username,
                            "roles", authorities,
                            "authenticated", auth.isAuthenticated()
                    );
                });
    }

    /**
     * Endpoint для перевірки статусу аутентифікації
     */
    @GetMapping("/auth/status")
    public Mono<Map<String, Object>> authStatus(Authentication authentication) {
        if (authentication != null) {
            return Mono.just(Map.of(
                    "authenticated", true,
                    "username", authentication.getName(),
                    "roles", authentication.getAuthorities() // всі авторизаційні дані, включаючи ролі
            ));
        }
        return Mono.just(Map.of("authenticated", false));
    }




    /**
     * Тестовий endpoint для симуляції помилки (тригерить Circuit Breaker)
     */
    @GetMapping("/simulate-error/{errorType}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Map<String, String>> simulateError(@PathVariable String errorType) {
        log.warn("Simulating error of type: {}", errorType);

        switch (errorType.toLowerCase()) {
            case "timeout":
                // Симуляція таймауту
                try {
                    Thread.sleep(15000); // Більше ніж timeout в Circuit Breaker (10s)
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                break;
            case "500":
                // Симуляція Internal Server Error
                return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Simulated Internal Server Error",
                    "type", "500",
                    "timestamp", String.valueOf(System.currentTimeMillis())
                ));
            case "503":
                // Симуляція Service Unavailable
                return ResponseEntity.status(503).body(Map.of(
                    "error", "Simulated Service Unavailable",
                    "type", "503",
                    "timestamp", String.valueOf(System.currentTimeMillis())
                ));
            default:
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Unknown error type. Use: timeout, 500, or 503",
                    "timestamp", String.valueOf(System.currentTimeMillis())
                ));
        }

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Error simulation completed",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    /**
     * Інформація про Circuit Breaker функціональність
     */
    @GetMapping("/circuit-breaker-info")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<Map<String, Object>> circuitBreakerInfo() {
        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Circuit Breaker is configured and active",
            "endpoints", Map.of(
                "status", "/api/circuit-breaker/status",
                "products-status", "/api/circuit-breaker/status/products-cb",
                "consumers-status", "/api/circuit-breaker/status/consumers-cb",
                "force-open", "/api/circuit-breaker/force-open/{name}",
                "force-close", "/api/circuit-breaker/force-close/{name}",
                "reset", "/api/circuit-breaker/reset/{name}"
            ),
            "monitoring", Map.of(
                "actuator-health", "/actuator/health",
                "circuitbreakers-health", "/actuator/health/circuitbreakers",
                "metrics", "/actuator/metrics/resilience4j.circuitbreaker.calls"
            ),
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
}
