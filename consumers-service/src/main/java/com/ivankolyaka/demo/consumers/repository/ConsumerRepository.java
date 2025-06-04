package com.ivankolyaka.demo.consumers.repository;

import com.ivankolyaka.demo.consumers.entity.Consumer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository для роботи зі споживачами
 */
@Repository
public interface ConsumerRepository extends JpaRepository<Consumer, Long> {

    /**
     * Знайти споживача з продуктами
     */
    @Query("SELECT c FROM Consumer c LEFT JOIN FETCH c.products WHERE c.idConsumer = :id")
    Optional<Consumer> findByIdWithProducts(@Param("id") Long id);

    /**
     * Знайти всіх споживачів з продуктами
     */
    @Query("SELECT DISTINCT c FROM Consumer c LEFT JOIN FETCH c.products")
    List<Consumer> findAllWithProducts();

    /**
     * Знайти споживачів за ID продукту
     */
    @Query("SELECT c FROM Consumer c JOIN c.products p WHERE p.idProduct = :productId")
    List<Consumer> findByProductId(@Param("productId") Long productId);
}

