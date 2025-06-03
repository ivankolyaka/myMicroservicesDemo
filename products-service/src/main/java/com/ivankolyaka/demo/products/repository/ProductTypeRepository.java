package com.ivankolyaka.demo.products.repository;

import com.ivankolyaka.demo.products.entity.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository для роботи з типами продуктів
 */
@Repository
public interface ProductTypeRepository extends JpaRepository<ProductType, Long> {
}

