package com.ivankolyaka.demo.discovery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфігурація безпеки для Eureka Server.
 * Захищає Eureka Dashboard та endpoints від неавторизованого доступу.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Налаштування правил безпеки
     * Дозволяє доступ до Eureka endpoints для сервісів,
     * але вимагає аутентифікацію для UI
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        // Дозволяємо доступ до Eureka API endpoints для реєстрації сервісів
                        .requestMatchers("/eureka/**").permitAll()
                        // Дозволяємо доступ до actuator endpoints
                        .requestMatchers("/actuator/**").permitAll()
                        // Всі інші запити (включаючи UI) вимагають аутентифікації
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> {}); // Використовуємо базову HTTP аутентифікацію

        return http.build();
    }

    /**
     * Створення користувачів для доступу до Eureka Dashboard
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
                .username("eureka")
                .password(passwordEncoder().encode("eureka"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user);
    }

    /**
     * Password encoder для шифрування паролів
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
