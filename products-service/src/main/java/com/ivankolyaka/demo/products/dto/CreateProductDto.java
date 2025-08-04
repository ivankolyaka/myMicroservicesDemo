package com.ivankolyaka.demo.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для створення нового продукту.
 * Не містить ID, оскільки він генерується автоматично
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Модель даних для створення нового продукту")
public class CreateProductDto {

    @NotNull(message = "Product type ID is required")
    @Schema(description = "Ідентифікатор типу продукту", example = "1", required = true)
    private Long productTypeId;

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    @Schema(description = "Назва продукту", example = "iPhone 15 Pro", required = true, maxLength = 100)
    private String productName;

    @Size(max = 500, message = "Product description must not exceed 500 characters")
    @Schema(description = "Опис продукту", example = "Новітній смартфон від Apple", maxLength = 500)
    private String productDescription;
}
