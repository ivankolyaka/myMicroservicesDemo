package com.ivankolyaka.demo.consumers.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity клас для таблиці T_Products_Copy.
 * Локальна копія продуктів для забезпечення автономності сервісу
 */
@Entity
@Table(name = "t_products_copy")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCopy {

    @Id
    @Column(name = "id_product")
    private Long idProduct;

    @Column(name = "product_type_id", nullable = false)
    private Long productTypeId;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "product_description", length = 500)
    private String productDescription;
}

