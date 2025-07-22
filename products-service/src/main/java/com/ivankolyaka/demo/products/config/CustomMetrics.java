package com.ivankolyaka.demo.products.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Компонент для кастомних метрик Products Service.
 * Додає специфічні метрики для бізнес-логіки
 */
@Component
@Slf4j
public class CustomMetrics {

    private final Counter productCreatedCounter;
    private final Counter productUpdatedCounter;
    private final Counter productDeletedCounter;
    private final Timer productCreationTimer;
    private final Timer productUpdateTimer;
    private final MeterRegistry meterRegistry;

    public CustomMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // Лічильники для CRUD операцій
        this.productCreatedCounter = Counter.builder("products.created.total")
                .description("Total number of products created")
                .tag("service", "products-service")
                .register(meterRegistry);

        this.productUpdatedCounter = Counter.builder("products.updated.total")
                .description("Total number of products updated")
                .tag("service", "products-service")
                .register(meterRegistry);

        this.productDeletedCounter = Counter.builder("products.deleted.total")
                .description("Total number of products deleted")
                .tag("service", "products-service")
                .register(meterRegistry);

        // Таймери для вимірювання тривалості операцій
        this.productCreationTimer = Timer.builder("products.creation.duration")
                .description("Time taken to create a product")
                .tag("service", "products-service")
                .register(meterRegistry);

        this.productUpdateTimer = Timer.builder("products.update.duration")
                .description("Time taken to update a product")
                .tag("service", "products-service")
                .register(meterRegistry);

        log.info("Custom metrics for Products Service initialized");
    }

    /**
     * Інкремент лічильника створених продуктів
     */
    public void incrementProductCreated() {
        productCreatedCounter.increment();
        log.debug("Product created counter incremented");
    }

    /**
     * Інкремент лічильника оновлених продуктів
     */
    public void incrementProductUpdated() {
        productUpdatedCounter.increment();
        log.debug("Product updated counter incremented");
    }

    /**
     * Інкремент лічильника видалених продуктів
     */
    public void incrementProductDeleted() {
        productDeletedCounter.increment();
        log.debug("Product deleted counter incremented");
    }

    /**
     * Отримання таймера для створення продукту
     */
    public Timer.Sample startProductCreationTimer() {
        return Timer.start(meterRegistry);
    }

    /**
     * Отримання таймера для оновлення продукту
     */
    public Timer.Sample startProductUpdateTimer() {
        return Timer.start(meterRegistry);
    }

    public Timer getProductCreationTimer() {
        return productCreationTimer; // or whatever the timer field is named
    }

    public Timer getProductUpdateTimer() {
        return productUpdateTimer; // or whatever the timer field is named
    }

}