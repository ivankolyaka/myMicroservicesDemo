package com.ivankolyaka.demo.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для передачі даних про продукт.
 * Використовується для відокремлення внутрішньої моделі від API
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {

    private Long idProduct;

    @NotNull(message = "Product type ID is required")
    private Long productTypeId;

    @NotBlank(message = "Product n is required")
    @Size(max = 100, message = "Product n must not exceed 100 characters")
    private String productName;

    @Size(max = 500, message = "Product description must not exceed 500 characters")
    private String productDescription;

    private String productTypeName;
}

