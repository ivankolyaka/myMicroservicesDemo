package com.ivankolyaka.demo.consumers.repository;

import com.ivankolyaka.demo.consumers.entity.ProductCopy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository для роботи з локальними копіями продуктів
 */
@Repository
public interface ProductCopyRepository extends JpaRepository<ProductCopy, Long> {
}

