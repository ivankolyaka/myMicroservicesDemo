package com.ivankolyaka.demo.products.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity клас для таблиці TC_ProductTypes.
 * Довідник типів продуктів
 */
@Entity
@Table(name = "tc_product_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product_type")
    private Long idProductType;

    @Column(name = "product_type_name", nullable = false, length = 50)
    private String productTypeName;
}

