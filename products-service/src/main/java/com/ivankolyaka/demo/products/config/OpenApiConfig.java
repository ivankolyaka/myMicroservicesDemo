package com.ivankolyaka.demo.products.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Конфігурація OpenAPI/Swagger для Products Service
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8001}")
    private String serverPort;

    @Value("${eureka.instance.hostname:localhost}")
    private String hostname;

    @Bean
    public OpenAPI productsServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Products Service API")
                        .description("API для управління продуктами в мікросервісній архітектурі")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Ivan Kolyaka")
                                .email("ivan.kolyaka@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://" + hostname + ":" + serverPort)
                                .description("Products Service - Direct Access"),
                        new Server()
                                .url("http://localhost:8000/api/products")
                                .description("Products Service - Via API Gateway")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT токен для авторизації через Keycloak")));
    }
}
