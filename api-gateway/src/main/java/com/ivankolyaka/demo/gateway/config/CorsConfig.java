package com.ivankolyaka.demo.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Конфігурація CORS для API Gateway.
 * Дозволяє запити з фронтенду (React) на порту 3000
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();

        // Дозволені домени (origins)
        corsConfig.setAllowedOriginPatterns(Arrays.asList(
            "http://localhost:8000",   // swagger для API Gateway
            "http://localhost:3000",    // React dev server
            "http://127.0.0.1:3000",   // Alternative localhost
            "http://localhost:3001",   // Backup port
            "https://localhost:3000"   // HTTPS variant
        ));

        // Дозволені HTTP методи
        corsConfig.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));

        // Дозволені заголовки
        corsConfig.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "Accept",
            "Origin",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers",
            "X-Requested-With"
        ));

        // Дозволити відправку cookies та credentials
        corsConfig.setAllowCredentials(true);

        // Заголовки, які можуть бути доступні клієнту
        corsConfig.setExposedHeaders(Arrays.asList(
            "Access-Control-Allow-Origin",
            "Access-Control-Allow-Credentials",
            "Authorization"
        ));

        // Час кешування preflight запитів (в секундах)
        corsConfig.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }

//мабуть можна було б і так:
//    @Bean
//    public WebFilter corsFilter() {
//        return (ServerWebExchange ctx, WebFilterChain chain) -> {
//            ServerHttpRequest request = ctx.getRequest();
//            if (CorsUtils.isCorsRequest(request)) {
//                ServerHttpResponse response = ctx.getResponse();
//                HttpHeaders headers = response.getHeaders();
//                headers.add("Access-Control-Allow-Origin", "http://localhost:3000");
//                headers.add("Access-Control-Allow-Methods", "GET, PUT, POST, DELETE, OPTIONS");
//                headers.add("Access-Control-Allow-Headers", "*");
//                headers.add("Access-Control-Allow-Credentials", "true");
//                headers.add("Access-Control-Max-Age", "3600");
//                if (request.getMethod() == HttpMethod.OPTIONS) {
//                    response.setStatusCode(HttpStatus.OK);
//                    return Mono.empty();
//                }
//            }
//            return chain.filter(ctx);
//        };
//    }

}
