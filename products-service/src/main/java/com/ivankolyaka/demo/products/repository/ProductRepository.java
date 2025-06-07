package com.ivankolyaka.demo.products.repository;

import com.ivankolyaka.demo.products.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository для роботи з продуктами.
 * Spring Data JPA автоматично генерує реалізацію
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Пошук продуктів за типом
     */
    List<Product> findByProductTypeId(Long productTypeId);

    /**
     * Пошук продукту за назвою
     */
    Optional<Product> findByProductName(String productName);

    /**
     * Кастомний запит для отримання продуктів з типами
     * Використовує JOIN FETCH для оптимізації запитів
     */
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.productType")
    List<Product> findAllWithTypes();
}

