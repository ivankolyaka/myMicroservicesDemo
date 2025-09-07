package com.ivankolyaka.demo.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcReactiveOAuth2UserService;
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

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:http://keycloak:8080/realms/microservices-realm}")
    private String issuerUri;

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

                // Дозволяємо CORS - важливо для роботи з React фронтендом
                .cors(Customizer.withDefaults())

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

                // Налаштування авторизації
                .authorizeExchange(exchanges -> exchanges
                        // Публічні endpoints
                        .pathMatchers("/actuator/**", "/", "/login**", "/error**").permitAll()

                        .pathMatchers("/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/v3/api-docs/**",
                                        "/v3/api-docs",
                                        "/swagger-resources/**",
                                        "/webjars/**"
                                ).permitAll()

                        // Тестові endpoints для перевіки доступності API Gateway (додамо контролер TestController)
                        .pathMatchers("/api/test/ping").permitAll()
                        .pathMatchers("/api/test/protected").hasAnyRole("wrk_role", "mngr_role")
//                        .pathMatchers("/api/test/user").hasAnyRole("wrk_role", "mngr_role")

                        // OPTIONS запити для CORS preflight - дозволяємо всім (використовується для CORS)
                        .pathMatchers("OPTIONS", "/**").permitAll()

                        // Products endpoints - GET доступ для всіх авторизованих
                        .pathMatchers("GET", "/api/products/**").hasAnyRole("wrk_role", "mngr_role")

                        // Products модифікація - тільки для менеджерів
                        .pathMatchers("POST", "/api/products/**").hasRole("mngr_role")
                        .pathMatchers("PUT", "/api/products/**").hasRole("mngr_role")
                        .pathMatchers("DELETE", "/api/products/**").hasRole("mngr_role")

                        // Consumers endpoints - GET доступ для всіх авторизованих
                        .pathMatchers("GET", "/api/consumers/**").hasAnyRole("wrk_role", "mngr_role")

                        // Consumers модифікація - тільки для менеджерів
                        .pathMatchers("POST", "/api/consumers/**").hasRole("mngr_role")
                        .pathMatchers("PUT", "/api/consumers/**").hasRole("mngr_role")
                        .pathMatchers("DELETE", "/api/consumers/**").hasRole("mngr_role")

                        // Всі інші запити вимагають аутентифікації
                        .anyExchange().authenticated()
                )





                // Налаштування logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository))
                )

                .oauth2Client(Customizer.withDefaults())

                .build();
    }

    /**
     * JWT Decoder для валідації токенів від Keycloak
     */
    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        return ReactiveJwtDecoders.fromIssuerLocation(issuerUri);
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

    @Bean
    public OidcReactiveOAuth2UserService oidcUserService() {
        return new KeycloakOidcUserService();
    }

}
