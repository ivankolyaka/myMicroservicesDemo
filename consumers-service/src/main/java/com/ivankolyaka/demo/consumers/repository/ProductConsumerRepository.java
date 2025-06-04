package com.ivankolyaka.demo.consumers.repository;

import com.ivankolyaka.demo.consumers.entity.ProductConsumer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository для роботи зі зв'язками продукт-споживач
 */
@Repository
public interface ProductConsumerRepository extends JpaRepository<ProductConsumer, ProductConsumer.ProductConsumerId> {

    /**
     * Видалити всі зв'язки для споживача
     */
    void deleteByConsumerId(Long consumerId);

    /**
     * Знайти всі зв'язки для споживача
     */
    List<ProductConsumer> findByConsumerId(Long consumerId);
}
