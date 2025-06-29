package com.ivankolyaka.demo.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Тестовий контролер для перевірки CORS та доступності API Gateway
 */
@RestController
@RequestMapping("/api/test")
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
}
