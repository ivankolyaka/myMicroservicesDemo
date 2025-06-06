package com.ivankolyaka.demo.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфігурація безпеки для Config Service.
 * Дозволяє доступ до актуаторів та конфігурацій тільки для аутентифікованих запитів
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        // Дозволяємо доступ до актуаторів
                        .requestMatchers("/actuator/**").permitAll()
                        // Всі інші запити вимагають аутентифікації
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> {}); // Використовуємо базову HTTP аутентифікацію
                //.httpBasic(Customizer.withDefaults()); // Use Customizer.withDefaults()

        return http.build();
    }
}