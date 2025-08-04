package com.ivankolyaka.demo.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Конфігурація OpenAPI/Swagger для API Gateway
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8000}")
    private String serverPort;

    @Value("${eureka.instance.hostname:localhost}")
    private String hostname;

    @Bean
    public OpenAPI apiGatewayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gateway")
                        .description("Централізована точка входу для всіх мікросервісів. " +
                                   "Забезпечує маршрутизацію, автентифікацію та авторизацію запитів.")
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
                                .description("API Gateway")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT токен для авторизації через Keycloak")));
    }

    @Bean
    public GroupedOpenApi gatewayApi() {
        return GroupedOpenApi.builder()
                .group("gateway")
                .displayName("API Gateway")
                .pathsToMatch("/**")
                .packagesToScan("com.ivankolyaka.demo.gateway.controller")
                .build();
    }
}
