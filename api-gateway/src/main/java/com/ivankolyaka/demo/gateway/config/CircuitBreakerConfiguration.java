package com.ivankolyaka.demo.gateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Конфігурація Circuit Breaker для API Gateway.
 * Налаштовує параметри відмовостійкості для кожного мікросервісу
 */
@Configuration
@Slf4j
public class CircuitBreakerConfiguration {

    /**
     * Загальний кастомайзер для всіх Circuit Breaker'ів
     * Встановлює базові параметри відмовостійкості
     */
    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> {
            factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                    .circuitBreakerConfig(getDefaultCircuitBreakerConfig())
                    .timeLimiterConfig(getDefaultTimeLimiterConfig())
                    .build());

            // Специфічна конфігурація для Products Service
            factory.configure(builder -> builder
                    .circuitBreakerConfig(getProductsCircuitBreakerConfig())
                    .timeLimiterConfig(getDefaultTimeLimiterConfig())
                    .build(), "products-cb");

            // Специфічна конфігурація для Consumers Service
            factory.configure(builder -> builder
                    .circuitBreakerConfig(getConsumersCircuitBreakerConfig())
                    .timeLimiterConfig(getDefaultTimeLimiterConfig())
                    .build(), "consumers-cb");

            log.info("Circuit Breaker configuration initialized");
        };
    }

    /**
     * Загальна конфігурація Circuit Breaker
     */
    private CircuitBreakerConfig getDefaultCircuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(10) // Розмір вікна для аналізу викликів
                .minimumNumberOfCalls(5) // Мінімальна кількість викликів для активації CB
                .failureRateThreshold(50) // Поріг відмов у відсотках (50%)
                .waitDurationInOpenState(Duration.ofSeconds(30)) // Час очікування у відкритому стані
                .permittedNumberOfCallsInHalfOpenState(3) // Кількість дозволених викликів у напіввідкритому стані
                .automaticTransitionFromOpenToHalfOpenEnabled(true) // Автоматичний перехід
                .build();
    }

    /**
     * Специфічна конфігурація для Products Service
     * Більш суворі параметри, оскільки це критичний сервіс
     */
    private CircuitBreakerConfig getProductsCircuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(15) // Більший розмір вікна
                .minimumNumberOfCalls(8) // Більше викликів для активації
                .failureRateThreshold(40) // Нижчий поріг відмов (40%)
                .waitDurationInOpenState(Duration.ofSeconds(45)) // Довший час очікування
                .permittedNumberOfCallsInHalfOpenState(5) // Більше тестових викликів
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
    }

    /**
     * Специфічна конфігурація для Consumers Service
     * Стандартні параметри
     */
    private CircuitBreakerConfig getConsumersCircuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(12)
                .minimumNumberOfCalls(6)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .permittedNumberOfCallsInHalfOpenState(4)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
    }

    /**
     * Конфігурація Time Limiter - обмеження часу виконання запитів
     */
    private TimeLimiterConfig getDefaultTimeLimiterConfig() {
        return TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(10)) // Максимальний час очікування відповіді
                .build();
    }
}
