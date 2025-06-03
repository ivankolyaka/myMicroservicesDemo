package com.ivankolyaka.demo.products.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Подія оновлення продукту.
 * Відправляється в Kafka для синхронізації даних в інших сервісах
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdatedEvent {
    private Long idProduct;
    private Long productTypeId;
    private String productName;
    private String productDescription;
}
