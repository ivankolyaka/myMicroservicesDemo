package com.ivankolyaka.demo.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Головний клас API Gateway.
 *
 * @EnableDiscoveryClient - дозволяє сервісу реєструватися в Eureka
 * API Gateway виступає єдиною точкою входу для всіх клієнтських запитів
 * та забезпечує маршрутизацію, безпеку та передачу токенів
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
