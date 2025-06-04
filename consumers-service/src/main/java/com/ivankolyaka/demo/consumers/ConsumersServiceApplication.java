package com.ivankolyaka.demo.consumers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Головний клас Consumers Service.
 *
 * @EnableDiscoveryClient - реєстрація в Eureka
 * @EnableFeignClients - активація Feign клієнтів
 * @EnableKafka - активація Kafka для обробки подій
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableKafka
public class ConsumersServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsumersServiceApplication.class, args);
    }
}


