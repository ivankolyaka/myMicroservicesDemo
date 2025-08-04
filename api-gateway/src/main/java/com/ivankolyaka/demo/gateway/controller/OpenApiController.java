package com.ivankolyaka.demo.gateway.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Контролер для надання інформації про доступні мікросервіси
 */
@RestController
@Tag(name = "Gateway Info", description = "Інформація про доступні мікросервіси")
public class OpenApiController {

    @Operation(summary = "Отримати список доступних сервісів",
               description = "Повертає список всіх доступних мікросервісів з їх endpoint'ами")
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> getAvailableServices() {
        List<Map<String, String>> services = new ArrayList<>();

        services.add(Map.of(
            "name", "products-service",
            "port", "8001",
            "swagger-ui", "http://localhost:8001/swagger-ui.html",
            "api-docs", "http://localhost:8001/v3/api-docs",
            "description", "API для управління продуктами"
        ));

        services.add(Map.of(
            "name", "consumers-service",
            "port", "8002",
            "swagger-ui", "http://localhost:8002/swagger-ui.html",
            "api-docs", "http://localhost:8002/v3/api-docs",
            "description", "API для управління споживачами"
        ));

        services.add(Map.of(
            "name", "api-gateway",
            "port", "8000",
            "swagger-ui", "http://localhost:8000/swagger-ui.html",
            "api-docs", "http://localhost:8000/v3/api-docs",
            "description", "API Gateway - централізована точка входу"
        ));

        return ResponseEntity.ok(Map.of(
            "title", "Мікросервісна архітектура - Доступні сервіси",
            "description", "Список всіх мікросервісів та їх документації",
            "version", "1.0.0",
            "services", services
        ));
    }

    @Operation(summary = "Перевірка стану Gateway",
               description = "Повертає інформацію про стан API Gateway")
    @GetMapping("/gateway/health")
    public ResponseEntity<Map<String, String>> getGatewayHealth() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "api-gateway",
            "port", "8000",
            "description", "API Gateway працює нормально"
        ));
    }
}
