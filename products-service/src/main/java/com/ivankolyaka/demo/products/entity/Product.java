package com.ivankolyaka.demo.products.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity клас для таблиці T_Products.
 * Представляє продукт в системі
 */
@Entity
@Table(name = "t_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product")
    private Long idProduct;

    @Column(name = "product_type_id", nullable = false)
    private Long productTypeId;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "product_description", length = 500)
    private String productDescription;

    /**
     * Зв'язок з таблицею типів продуктів
     * ManyToOne - багато продуктів можуть мати один тип
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_type_id", insertable = false, updatable = false)
    private ProductType productType;
}
