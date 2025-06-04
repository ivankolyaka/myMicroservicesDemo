package com.ivankolyaka.demo.consumers.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для відповіді без поля consumerDescription.
 * Використовується при запитах з Products Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsumerResponseDto {
    private Long idConsumer;
    private Long consumerTypeId;
    private String consumerName;
}

