package com.ivankolyaka.demo.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Головний клас Discovery Service (Eureka Server).
 *
 * @EnableEurekaServer - активує Eureka Server для реєстрації мікросервісів.
 * Цей сервіс дозволяє мікросервісам динамічно знаходити один одного
 * без жорсткої прив'язки до IP-адрес та портів.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
