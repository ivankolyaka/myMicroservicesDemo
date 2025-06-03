package com.ivankolyaka.demo.products;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Головний клас Products Service.
 *
 * @EnableDiscoveryClient - реєстрація в Eureka
 * @EnableFeignClients - активація Feign клієнтів для синхронної комунікації
 * @EnableKafka - активація Kafka для асинхронної комунікації
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableKafka
public class ProductsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductsServiceApplication.class, args);
    }
}

