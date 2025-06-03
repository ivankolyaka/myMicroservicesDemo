package com.ivankolyaka.demo.products.client;

import com.ivankolyaka.demo.products.dto.ConsumerDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

/**
 * WebClient для асинхронної комунікації з Consumers Service.
 * Використовує реактивний підхід для неблокуючих запитів
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ConsumersWebClient {

    private final WebClient.Builder webClientBuilder;

    /**
     * Асинхронне отримання споживачів для продукту
     * Повертає Flux для потокової обробки результатів
     */
    public Flux<ConsumerDto> getConsumersByProductIdAsync(Long productId) {
        log.debug("Async request to get consumers for product: {}", productId);

        return webClientBuilder
                .baseUrl("http://consumers-service")
                .build()
                .get()
                .uri("/api/consumers/by-product/{productId}", productId)
                .retrieve()
                .bodyToFlux(ConsumerDto.class)
                .doOnError(error -> log.error("Error fetching consumers for product {}: {}",
                        productId, error.getMessage()))
                .onErrorResume(error -> Flux.empty());
    }
}

