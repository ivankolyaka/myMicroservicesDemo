package com.ivankolyaka.demo.products.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Подія створення нового продукту.
 * Відправляється в Kafka для інформування інших сервісів
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedEvent {
    private Long idProduct;
    private Long productTypeId;
    private String productName;
    private String productDescription;
}

