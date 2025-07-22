package com.ivankolyaka.demo.products.service;

import com.ivankolyaka.demo.products.config.CustomMetrics;
import com.ivankolyaka.demo.products.dto.CreateProductDto;
import com.ivankolyaka.demo.products.dto.ProductDto;
import com.ivankolyaka.demo.products.entity.Product;
import com.ivankolyaka.demo.products.event.ProductCreatedEvent;
import com.ivankolyaka.demo.products.event.ProductUpdatedEvent;
import com.ivankolyaka.demo.products.exception.ResourceNotFoundException;
import com.ivankolyaka.demo.products.mapper.ProductMapper;
import com.ivankolyaka.demo.products.repository.ProductRepository;
import com.ivankolyaka.demo.products.repository.ProductTypeRepository;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервіс для бізнес-логіки роботи з продуктами.
 * Обробляє CRUD операції та відправляє події в Kafka
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductTypeRepository productTypeRepository;
    private final ProductMapper productMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CustomMetrics customMetrics;

    private static final String PRODUCT_TOPIC = "product-events";

    /**
     * Отримання всіх продуктів з інформацією про типи
     */
    public List<ProductDto> getAllProducts() {
        log.debug("Fetching all products");
        List<Product> products = productRepository.findAllWithTypes();
        return productMapper.toDtoList(products);
    }

    /**
     * Отримання продукту за ID
     */
    public ProductDto getProductById(Long id) {
        log.debug("Fetching product with id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return productMapper.toDto(product);
    }

    /**
     * Створення нового продукту
     * Після збереження відправляє подію ProductCreated в Kafka
     */
    public ProductDto createProduct(CreateProductDto createDto) {
        log.debug("Creating new product: {}", createDto.getProductName());

        // Початок вимірювання часу створення
        Timer.Sample timer = customMetrics.startProductCreationTimer();

        try {
            // Перевірка існування типу продукту
            if (!productTypeRepository.existsById(createDto.getProductTypeId())) {
                throw new ResourceNotFoundException("Product type not found with id: " + createDto.getProductTypeId());
            }

            Product product = productMapper.toEntity(createDto);
            Product savedProduct = productRepository.save(product);

            // Завантаження зв'язаного типу продукту
            savedProduct = productRepository.findById(savedProduct.getIdProduct())
                    .orElseThrow(() -> new IllegalStateException("Just saved product not found"));

            ProductDto productDto = productMapper.toDto(savedProduct);

            // Відправка події в Kafka
            sendProductCreatedEvent(productDto);

            // Інкремент метрики
            customMetrics.incrementProductCreated();

            log.info("Product created successfully with id: {}", savedProduct.getIdProduct());
            return productDto;
        } finally {
            // Завершення вимірювання часу
            timer.stop(customMetrics.getProductCreationTimer());
        }
    }

    /**
     * Оновлення існуючого продукту
     * Після оновлення відправляє подію ProductUpdated в Kafka
     */
    public ProductDto updateProduct(Long id, ProductDto updateDto) {
        log.debug("Updating product with id: {}", id);

        // Початок вимірювання часу оновлення
        Timer.Sample timer = customMetrics.startProductUpdateTimer();

        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

            // Перевірка існування типу продукту якщо він змінюється
            if (!product.getProductTypeId().equals(updateDto.getProductTypeId())) {
                if (!productTypeRepository.existsById(updateDto.getProductTypeId())) {
                    throw new ResourceNotFoundException("Product type not found with id: " + updateDto.getProductTypeId());
                }
            }

            productMapper.updateEntityFromDto(updateDto, product);
            Product updatedProduct = productRepository.save(product);

            // Завантаження оновленого продукту з типом
            updatedProduct = productRepository.findById(updatedProduct.getIdProduct())
                    .orElseThrow(() -> new IllegalStateException("Just updated product not found"));

            ProductDto productDto = productMapper.toDto(updatedProduct);

            // Відправка події в Kafka
            sendProductUpdatedEvent(productDto);

            // Інкремент метрики
            customMetrics.incrementProductUpdated();

            log.info("Product updated successfully with id: {}", id);
            return productDto;
        } finally {
            // Завершення вимірювання часу
            timer.stop(customMetrics.getProductUpdateTimer());
        }
    }

    /**
     * Видалення продукту
     */
    public void deleteProduct(Long id) {
        log.debug("Deleting product with id: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }

        productRepository.deleteById(id);

        // Інкремент метрики
        customMetrics.incrementProductDeleted();

        log.info("Product deleted successfully with id: {}", id);
    }

    /**
     * Отримання продуктів за типом
     */
    public List<ProductDto> getProductsByType(Long typeId) {
        log.debug("Fetching products by type id: {}", typeId);
        List<Product> products = productRepository.findByProductTypeId(typeId);
        return productMapper.toDtoList(products);
    }

    /**
     * Відправка події про створення продукту
     */
    private void sendProductCreatedEvent(ProductDto product) {
        ProductCreatedEvent event = new ProductCreatedEvent(
                product.getIdProduct(),
                product.getProductTypeId(),
                product.getProductName(),
                product.getProductDescription()
        );

        kafkaTemplate.send(PRODUCT_TOPIC, "product-created", event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Product created event sent successfully for product id: {}", product.getIdProduct());
                    } else {
                        log.error("Failed to send product created event for product id: {}", product.getIdProduct(), ex);
                    }
                });
    }

    /**
     * Відправка події про оновлення продукту
     */
    private void sendProductUpdatedEvent(ProductDto product) {
        ProductUpdatedEvent event = new ProductUpdatedEvent(
                product.getIdProduct(),
                product.getProductTypeId(),
                product.getProductName(),
                product.getProductDescription()
        );

        kafkaTemplate.send(PRODUCT_TOPIC, "product-updated", event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Product updated event sent successfully for product id: {}", product.getIdProduct());
                    } else {
                        log.error("Failed to send product updated event for product id: {}", product.getIdProduct(), ex);
                    }
                });
    }
}
