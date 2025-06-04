package com.ivankolyaka.demo.consumers.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO для передачі даних про споживача
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsumerDto {

    private Long idConsumer;

    @NotNull(message = "Consumer type ID is required")
    private Long consumerTypeId;

    @NotBlank(message = "Consumer name is required")
    @Size(max = 100, message = "Consumer name must not exceed 100 characters")
    private String consumerName;

    @Size(max = 500, message = "Consumer description must not exceed 500 characters")
    private String consumerDescription;

    private Set<Long> productIds;
}

