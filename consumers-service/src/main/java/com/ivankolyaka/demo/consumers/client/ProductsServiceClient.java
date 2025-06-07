package com.ivankolyaka.demo.consumers.client;

import com.ivankolyaka.demo.consumers.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign клієнт для синхронної комунікації з Products Service
 */
@FeignClient(name = "products-service", path = "/api/products")
public interface ProductsServiceClient {

    /**
     * Отримання продукту за ID
     */
    @GetMapping("/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);
}

