package com.ivankolyaka.demo.consumers.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для продукту, отриманого з Products Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    private Long idProduct;
    private Long productTypeId;
    private String productName;
    private String productDescription;
}


