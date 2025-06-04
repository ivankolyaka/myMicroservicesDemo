package com.ivankolyaka.demo.consumers.service;

import com.ivankolyaka.demo.consumers.client.ProductsServiceClient;
import com.ivankolyaka.demo.consumers.dto.ProductDto;
import com.ivankolyaka.demo.consumers.entity.ProductCopy;
import com.ivankolyaka.demo.consumers.event.ProductCreatedEvent;
import com.ivankolyaka.demo.consumers.event.ProductUpdatedEvent;
import com.ivankolyaka.demo.consumers.mapper.ProductMapper;
import com.ivankolyaka.demo.consumers.repository.ProductCopyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервіс для синхронізації локальних копій продуктів.
 * Слухає події з Kafka та оновлює локальну базу даних
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductSyncService {

    private final ProductCopyRepository productCopyRepository;
    private final ProductsServiceClient productsServiceClient;
    private final ProductMapper productMapper;

    /**
     * Обробка події створення продукту
     * Завантажує повну інформацію про продукт та зберігає локально
     */
    @KafkaListener(topics = "product-events",
            groupId = "consumers-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleProductCreated(ProductCreatedEvent event) {
        log.info("Received product created event for product: {}", event.getIdProduct());

        try {
            // Завантажуємо повну інформацію про продукт
            ProductDto productDto = productsServiceClient.getProductById(event.getIdProduct());

            // Зберігаємо локальну копію
            ProductCopy productCopy = productMapper.toEntity(productDto);
            productCopyRepository.save(productCopy);

            log.info("Successfully saved local copy of product: {}", event.getIdProduct());
        } catch (Exception e) {
            log.error("Failed to sync product {}: {}", event.getIdProduct(), e.getMessage());
        }
    }

    /**
     * Обробка події оновлення продукту
     * Оновлює локальну копію продукту
     */
    @KafkaListener(topics = "product-events",
            groupId = "consumers-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleProductUpdated(ProductUpdatedEvent event) {
        log.info("Received product updated event for product: {}", event.getIdProduct());

        try {
            // Завантажуємо оновлену інформацію про продукт
            ProductDto productDto = productsServiceClient.getProductById(event.getIdProduct());

            // Оновлюємо локальну копію
            ProductCopy productCopy = productMapper.toEntity(productDto);
            productCopyRepository.save(productCopy);

            log.info("Successfully updated local copy of product: {}", event.getIdProduct());
        } catch (Exception e) {
            log.error("Failed to sync product update {}: {}", event.getIdProduct(), e.getMessage());
        }
    }
}
