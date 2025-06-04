package com.ivankolyaka.demo.consumers.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity клас для таблиці TX_ProductsConsumers.
 * Представляє зв'язок між продуктом та споживачем
 */
@Entity
@Table(name = "tx_products_consumers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ProductConsumer.ProductConsumerId.class)
public class ProductConsumer {

    @Id
    @Column(name = "product_id")
    private Long productId;

    @Id
    @Column(name = "consumer_id")
    private Long consumerId;

    @Column(name = "date_created")
    private LocalDateTime dateCreated = LocalDateTime.now();

    /**
     * Композитний ключ для таблиці зв'язків
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductConsumerId implements Serializable {
        private Long productId;
        private Long consumerId;
    }
}

