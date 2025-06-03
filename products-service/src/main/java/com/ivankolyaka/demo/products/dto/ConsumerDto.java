package com.ivankolyaka.demo.products.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для споживача.
 * Використовується для отримання даних з Consumers Service
 * без поля ConsumerDescription для оптимізації
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsumerDto {
    private Long idConsumer;
    private Long consumerTypeId;
    private String consumerName;
    // ConsumerDescription виключено згідно з вимогами
}

