package com.ivankolyaka.demo.consumers.service;

import com.ivankolyaka.demo.consumers.client.ProductsServiceClient;
import com.ivankolyaka.demo.consumers.dto.ConsumerDto;
import com.ivankolyaka.demo.consumers.dto.ConsumerResponseDto;
import com.ivankolyaka.demo.consumers.dto.CreateConsumerDto;
import com.ivankolyaka.demo.consumers.dto.ProductDto;
import com.ivankolyaka.demo.consumers.entity.Consumer;
import com.ivankolyaka.demo.consumers.entity.ProductConsumer;
import com.ivankolyaka.demo.consumers.entity.ProductCopy;
import com.ivankolyaka.demo.consumers.exception.ResourceNotFoundException;
import com.ivankolyaka.demo.consumers.mapper.ConsumerMapper;
import com.ivankolyaka.demo.consumers.repository.ConsumerRepository;
import com.ivankolyaka.demo.consumers.repository.ProductConsumerRepository;
import com.ivankolyaka.demo.consumers.repository.ProductCopyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Сервіс для бізнес-логіки роботи зі споживачами.
 * Обробляє CRUD операції та управляє зв'язками з продуктами
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConsumerService {

    private final ConsumerRepository consumerRepository;
    private final ProductCopyRepository productCopyRepository;
    private final ProductConsumerRepository productConsumerRepository;
    private final ConsumerMapper consumerMapper;
    private final ProductsServiceClient productsServiceClient;

    /**
     * Отримання всіх споживачів з їх продуктами
     */
    public List<ConsumerDto> getAllConsumers() {
        log.debug("Fetching all consumers");
        List<Consumer> consumers = consumerRepository.findAllWithProducts();
        return consumerMapper.toDtoList(consumers);
    }

    /**
     * Отримання споживача за ID
     */
    public ConsumerDto getConsumerById(Long id) {
        log.debug("Fetching consumer with id: {}", id);
        Consumer consumer = consumerRepository.findByIdWithProducts(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consumer not found with id: " + id));
        return consumerMapper.toDto(consumer);
    }

    /**
     * Створення нового споживача з прив'язкою до продуктів
     */
    public ConsumerDto createConsumer(CreateConsumerDto createDto) {
        log.debug("Creating new consumer: {}", createDto.getConsumerName());

        Consumer consumer = consumerMapper.toEntity(createDto);
        Consumer savedConsumer = consumerRepository.save(consumer);

        // Прив'язка до продуктів якщо вказані
        if (createDto.getProductIds() != null && !createDto.getProductIds().isEmpty()) {
            linkConsumerToProducts(savedConsumer.getIdConsumer(), createDto.getProductIds());

            // Перезавантаження з продуктами
            savedConsumer = consumerRepository.findByIdWithProducts(savedConsumer.getIdConsumer())
                    .orElseThrow(() -> new IllegalStateException("Just saved consumer not found"));
        }

        log.info("Consumer created successfully with id: {}", savedConsumer.getIdConsumer());
        return consumerMapper.toDto(savedConsumer);
    }

    /**
     * Оновлення існуючого споживача
     */
    public ConsumerDto updateConsumer(Long id, ConsumerDto updateDto) {
        log.debug("Updating consumer with id: {}", id);

        Consumer consumer = consumerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consumer not found with id: " + id));

        consumerMapper.updateEntityFromDto(updateDto, consumer);
        Consumer updatedConsumer = consumerRepository.save(consumer);

        // Оновлення зв'язків з продуктами
        if (updateDto.getProductIds() != null) {
            updateConsumerProducts(id, updateDto.getProductIds());

            // Перезавантаження з оновленими продуктами
            updatedConsumer = consumerRepository.findByIdWithProducts(id)
                    .orElseThrow(() -> new IllegalStateException("Just updated consumer not found"));
        }

        log.info("Consumer updated successfully with id: {}", id);
        return consumerMapper.toDto(updatedConsumer);
    }

    /**
     * Видалення споживача
     */
    public void deleteConsumer(Long id) {
        log.debug("Deleting consumer with id: {}", id);

        if (!consumerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Consumer not found with id: " + id);
        }

        // Спочатку видаляємо всі зв'язки
        productConsumerRepository.deleteByConsumerId(id);

        // Потім видаляємо споживача
        consumerRepository.deleteById(id);
        log.info("Consumer deleted successfully with id: {}", id);
    }

    /**
     * Отримання споживачів за ID продукту (для запитів з Products Service)
     */
    public List<ConsumerResponseDto> getConsumersByProductId(Long productId) {
        log.debug("Fetching consumers for product id: {}", productId);
        List<Consumer> consumers = consumerRepository.findByProductId(productId);
        return consumerMapper.toResponseDtoList(consumers);
    }

    /**
     * Прив'язка споживача до продуктів
     * Спочатку перевіряє наявність продуктів локально,
     * якщо не знайдено - завантажує з Products Service
     */
    private void linkConsumerToProducts(Long consumerId, Set<Long> productIds) {
        log.debug("Linking consumer {} to products: {}", consumerId, productIds);

        for (Long productId : productIds) {
            // Перевірка наявності продукту локально
            if (!productCopyRepository.existsById(productId)) {
                // Якщо продукт не знайдено локально, завантажуємо з Products Service
                try {
                    ProductDto product = productsServiceClient.getProductById(productId);
                    saveProductCopy(product);
                } catch (Exception e) {
                    log.error("Failed to fetch product {} from Products Service", productId, e);
                    throw new ResourceNotFoundException("Product not found with id: " + productId);
                }
            }

            // Створення зв'язку
            ProductConsumer link = new ProductConsumer();
            link.setConsumerId(consumerId);
            link.setProductId(productId);
            link.setDateCreated(LocalDateTime.now());
            productConsumerRepository.save(link);
        }
    }

    /**
     * Оновлення зв'язків споживача з продуктами
     */
    private void updateConsumerProducts(Long consumerId, Set<Long> newProductIds) {
        log.debug("Updating products for consumer {}", consumerId);

        // Видаляємо старі зв'язки
        productConsumerRepository.deleteByConsumerId(consumerId);

        // Створюємо нові
        linkConsumerToProducts(consumerId, newProductIds);
    }

    /**
     * Збереження локальної копії продукту
     */
    private void saveProductCopy(ProductDto productDto) {
        ProductCopy productCopy = new ProductCopy();
        productCopy.setIdProduct(productDto.getIdProduct());
        productCopy.setProductTypeId(productDto.getProductTypeId());
        productCopy.setProductName(productDto.getProductName());
        productCopy.setProductDescription(productDto.getProductDescription());

        productCopyRepository.save(productCopy);
        log.debug("Saved local copy of product: {}", productDto.getIdProduct());
    }
}

