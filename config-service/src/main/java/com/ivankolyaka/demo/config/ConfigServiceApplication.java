package com.ivankolyaka.demo.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Головний клас Config Service.
 *
 * @EnableConfigServer - активує функціонал Config Server
 * Цей сервіс надає централізовану конфігурацію для всіх мікросервісів
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}

