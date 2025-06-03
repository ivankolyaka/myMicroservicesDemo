package com.ivankolyaka.demo.products.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Конфігурація Kafka топіків.
 * Автоматично створює необхідні топіки при старті додатку
 */
@Configuration
public class KafkaConfig {

    /**
     * Топік для подій продуктів
     * Партиції: 3, Реплікація: 1 (для development)
     */
    @Bean
    public NewTopic productEventsTopic() {
        return TopicBuilder.name("product-events")
                .partitions(3)
                .replicas(1)
                .build();
    }
}

