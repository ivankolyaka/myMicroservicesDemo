package com.ivankolyaka.demo.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Модель даних споживача")
public class ConsumerDto {
    @Schema(description = "Унікальний ідентифікатор споживача", example = "1")
    private Long idConsumer;

    @Schema(description = "Ідентифікатор типу споживача", example = "1")
    private Long consumerTypeId;

    @Schema(description = "Назва споживача", example = "ТОВ \"Інноваційні технології\"")
    private String consumerName;
    // ConsumerDescription виключено згідно з вимогами
}
