package com.ivankolyaka.demo.consumers.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity клас для таблиці T_Consumers.
 * Представляє споживача в системі
 */
@Entity
@Table(name = "t_consumers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Consumer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_consumer")
    private Long idConsumer;

    @Column(name = "consumer_type_id", nullable = false)
    private Long consumerTypeId;

    @Column(name = "consumer_name", nullable = false, length = 100)
    private String consumerName;

    @Column(name = "consumer_description", length = 500)
    private String consumerDescription;

    /**
     * Зв'язок багато-до-багатьох з продуктами
     * Використовує проміжну таблицю TX_ProductsConsumers
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tx_products_consumers",
            joinColumns = @JoinColumn(name = "consumer_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<ProductCopy> products = new HashSet<>();
}

