package com.ivankolyaka.demo.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;

/**
 * Конфігурація безпеки для API Gateway.
 * Налаштовує OAuth2 аутентифікацію через Keycloak та контроль доступу
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    /**
     * Основна конфігурація безпеки
     * Налаштовує OAuth2 Login, захист endpoints та logout
     */
    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(
            ServerHttpSecurity http,
            ReactiveClientRegistrationRepository clientRegistrationRepository) {

        return http
                // Вимикаємо CSRF для REST API
                .csrf(csrf -> csrf.disable())

                // Налаштування авторизації
                .authorizeExchange(exchanges -> exchanges
                        // Публічні endpoints
                        .pathMatchers("/actuator/**", "/", "/login**", "/error**").permitAll()

                        // Products endpoints - доступ для всіх авторизованих
                        .pathMatchers("/api/products/api/products").hasAnyRole("wrk_role", "mngr_role")

                        // Products модифікація - тільки для менеджерів
                        .pathMatchers("/api/products/api/products/**").hasRole("mngr_role")

                        // Consumers endpoints - доступ для всіх авторизованих
                        .pathMatchers("/api/consumers/api/consumers").hasAnyRole("wrk_role", "mngr_role")

                        // Consumers модифікація - тільки для менеджерів
                        .pathMatchers("/api/consumers/api/consumers/**").hasRole("mngr_role")

                        // Всі інші запити вимагають аутентифікації
                        .anyExchange().authenticated()
                )

                // OAuth2 Login через Keycloak (форма логіна, для браузерного тестування і роботи!)
                .oauth2Login(oauth2 -> oauth2
                        .authorizationRequestResolver(
                                new CustomAuthorizationRequestResolver(clientRegistrationRepository)
                        )
                )

                // OAuth2 Resource Server для валідації JWT токенів
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(new KeycloakJwtAuthenticationConverter())
                        )
                )

                // Налаштування logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository))
                )

                .oauth2Client(Customizer.withDefaults())

                .build();
    }


    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        return ReactiveJwtDecoders.fromIssuerLocation("http://localhost:8080/realms/microservices-realm");
    }

    /**
     * Обробник успішного logout
     * Забезпечує logout як з додатку, так і з Keycloak
     */
    @Bean
    public ServerLogoutSuccessHandler oidcLogoutSuccessHandler(
            ReactiveClientRegistrationRepository clientRegistrationRepository) {
        OidcClientInitiatedServerLogoutSuccessHandler handler =
                new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri("{baseUrl}/");
        return handler;
    }
}
