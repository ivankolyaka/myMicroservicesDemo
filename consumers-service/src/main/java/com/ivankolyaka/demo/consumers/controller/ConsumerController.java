package com.ivankolyaka.demo.consumers.controller;

import com.ivankolyaka.demo.consumers.dto.ConsumerDto;
import com.ivankolyaka.demo.consumers.dto.ConsumerResponseDto;
import com.ivankolyaka.demo.consumers.dto.CreateConsumerDto;
import com.ivankolyaka.demo.consumers.service.ConsumerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контролер для управління споживачами.
 * Реалізує CRUD операції з контролем доступу на основі ролей
 */
@RestController
@RequestMapping("/api/consumers")
@RequiredArgsConstructor
@Slf4j
public class ConsumerController {

    private final ConsumerService consumerService;

    @PreAuthorize("hasAuthority('mngr_role')")
    @GetMapping("/getDemoInfo")
    public String getDemoInfo() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        return "Principal: " + authentication.getPrincipal() + " * Credentials: " + authentication.getCredentials() +" * Scopes: " + authentication.getAuthorities();
//        return "ffff";
    }


    /**
     * Отримання всіх споживачів
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ConsumerDto>> getAllConsumers() {
        log.info("REST request to get all consumers");
        List<ConsumerDto> consumers = consumerService.getAllConsumers();
        return ResponseEntity.ok(consumers);
    }

    /**
     * Отримання споживача за ID
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<ConsumerDto> getConsumerById(@PathVariable Long id) {
        log.info("REST request to get consumer: {}", id);
        ConsumerDto consumer = consumerService.getConsumerById(id);
        return ResponseEntity.ok(consumer);
    }

    /**
     * Створення нового споживача
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @PostMapping
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ConsumerDto> createConsumer(@Valid @RequestBody CreateConsumerDto createDto) {
        log.info("REST request to create consumer: {}", createDto.getConsumerName());
        ConsumerDto createdConsumer = consumerService.createConsumer(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdConsumer);
    }

    /**
     * Оновлення існуючого споживача
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ConsumerDto> updateConsumer(
            @PathVariable Long id,
            @Valid @RequestBody ConsumerDto updateDto) {
        log.info("REST request to update consumer: {}", id);
        ConsumerDto updatedConsumer = consumerService.updateConsumer(id, updateDto);
        return ResponseEntity.ok(updatedConsumer);
    }

    /**
     * Видалення споживача
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Void> deleteConsumer(@PathVariable Long id) {
        log.info("REST request to delete consumer: {}", id);
        consumerService.deleteConsumer(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Отримання споживачів за ID продукту
     * Endpoint для запитів з Products Service
     * Повертає спрощені DTO без опису
     */
    @GetMapping("/by-product/{productId}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ConsumerResponseDto>> getConsumersByProductId(@PathVariable Long productId) {
        log.info("REST request to get consumers for product: {}", productId);
        List<ConsumerResponseDto> consumers = consumerService.getConsumersByProductId(productId);
        return ResponseEntity.ok(consumers);
    }
}

