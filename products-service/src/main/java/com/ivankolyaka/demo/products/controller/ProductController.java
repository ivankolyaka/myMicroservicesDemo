package com.ivankolyaka.demo.products.controller;

import com.ivankolyaka.demo.products.dto.CreateProductDto;
import com.ivankolyaka.demo.products.dto.ProductDto;
import com.ivankolyaka.demo.products.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контролер для управління продуктами.
 * Реалізує CRUD операції з контролем доступу на основі ролей
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * Отримання всіх продуктів
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("REST request to get all products");
        List<ProductDto> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Отримання продукту за ID
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        log.info("REST request to get product: {}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Створення нового продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @PostMapping
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody CreateProductDto createDto) {
        log.info("REST request to create product: {}", createDto.getProductName());
        ProductDto createdProduct = productService.createProduct(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    /**
     * Оновлення існуючого продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto updateDto) {
        log.info("REST request to update product: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, updateDto);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Видалення продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("REST request to delete product: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Отримання продуктів за типом
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @GetMapping("/by-type/{typeId}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ProductDto>> getProductsByType(@PathVariable Long typeId) {
        log.info("REST request to get products by type: {}", typeId);
        List<ProductDto> products = productService.getProductsByType(typeId);
        return ResponseEntity.ok(products);
    }
}

