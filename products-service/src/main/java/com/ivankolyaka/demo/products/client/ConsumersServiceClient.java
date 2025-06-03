package com.ivankolyaka.demo.products.client;

import com.ivankolyaka.demo.products.dto.ConsumerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Feign клієнт для синхронної комунікації з Consumers Service.
 * @FeignClient автоматично створює проксі для виклику REST endpoints
 */
@FeignClient(name = "consumers-service", path = "/api/consumers")
public interface ConsumersServiceClient {

    /**
     * Отримання списку споживачів для конкретного продукту
     */
    @GetMapping("/by-product/{productId}")
    List<ConsumerDto> getConsumersByProductId(@PathVariable Long productId);
}

