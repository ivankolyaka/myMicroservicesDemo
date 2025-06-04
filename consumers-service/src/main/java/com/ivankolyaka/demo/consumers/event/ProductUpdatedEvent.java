package com.ivankolyaka.demo.consumers.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Подія оновлення продукту.
 * Структура відповідає події з Products Service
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


