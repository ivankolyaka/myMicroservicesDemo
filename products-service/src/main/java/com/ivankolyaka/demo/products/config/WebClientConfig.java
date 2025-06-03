package com.ivankolyaka.demo.products.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Конфігурація WebClient для асинхронних запитів.
 * Включає load balancing та автоматичну передачу OAuth2 токенів
 */
@Configuration
public class WebClientConfig {

    /**
     * WebClient.Builder з підтримкою load balancing та OAuth2
     * Для servlet середовища використовуємо кастомний filter
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .filter(bearerTokenExchangeFilterFunction());
    }

    /**
     * Exchange filter для додавання Bearer токена до запитів
     * Витягує токен з SecurityContext і додає до заголовків
     */
    private ExchangeFilterFunction bearerTokenExchangeFilterFunction() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();

                ClientRequest authorizedRequest = ClientRequest.from(clientRequest)
                        .header("Authorization", "Bearer " + jwt.getTokenValue())
                        .build();

                return Mono.just(authorizedRequest);
            }

            return Mono.just(clientRequest);
        });
    }
}

// ========== Альтернативний варіант якщо потрібна повна OAuth2 підтримка ==========
// package com.example.products.config;
//
// import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
// import org.springframework.cloud.client.loadbalancer.LoadBalanced;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.oauth2.client.*;
// import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
// import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizedClientManager;
// import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
// import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
// import org.springframework.web.reactive.function.client.WebClient;
//
// /**
//  * Альтернативна конфігурація з повною OAuth2 підтримкою
//  * Використовуйте якщо потрібен client credentials flow або refresh tokens
//  */
// @Configuration
// @ConditionalOnProperty(name = "oauth2.client.enabled", havingValue = "true")
// public class OAuth2WebClientConfig {
//
//     @Bean
//     @LoadBalanced
//     public WebClient.Builder oauth2WebClientBuilder(OAuth2AuthorizedClientManager authorizedClientManager) {
//         ServletOAuth2AuthorizedClientExchangeFilterFunction oauth2Client =
//             new ServletOAuth2AuthorizedClientExchangeFilterFunction(authorizedClientManager);
//
//         // Використовувати поточного авторизованого клієнта
//         oauth2Client.setDefaultOAuth2AuthorizedClient(true);
//
//         return WebClient.builder()
//             .filter(oauth2Client);
//     }
//
//     @Bean
//     public OAuth2AuthorizedClientManager authorizedClientManager(
//             ClientRegistrationRepository clientRegistrationRepository,
//             OAuth2AuthorizedClientRepository authorizedClientRepository) {
//
//         OAuth2AuthorizedClientProvider authorizedClientProvider =
//             OAuth2AuthorizedClientProviderBuilder.builder()
//                 .authorizationCode()
//                 .refreshToken()
//                 .clientCredentials()
//                 .build();
//
//         DefaultOAuth2AuthorizedClientManager authorizedClientManager =
//             new DefaultOAuth2AuthorizedClientManager(
//                 clientRegistrationRepository, authorizedClientRepository);
//
//         authorizedClientManager.setAuthorizedClientProvider(authorizedClientProvider);
//
//         return authorizedClientManager;
//     }
// }








// *******************СТАРА ВЕРСІЯ *****************
//import org.springframework.cloud.client.loadbalancer.LoadBalanced;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
//import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
//import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
//import org.springframework.web.reactive.function.client.WebClient;
//
///**
// * Конфігурація WebClient для асинхронних запитів.
// * Включає load balancing та автоматичну передачу OAuth2 токенів
// */
//@Configuration
//public class WebClientConfig {
//
//    /**
//     * WebClient.Builder з підтримкою load balancing та OAuth2
//     * Автоматично додає Authorization header з токеном
//     */
//    @Bean
//    @LoadBalanced
//    public WebClient.Builder webClientBuilder(
//            ClientRegistrationRepository clientRegistrationRepository,
//            OAuth2AuthorizedClientRepository authorizedClientRepository) {
//
//        ServletOAuth2AuthorizedClientExchangeFilterFunction oauth2Client =
//                new ServletOAuth2AuthorizedClientExchangeFilterFunction(
//                        clientRegistrationRepository,
//                        authorizedClientRepository
//                );
//
//        oauth2Client.setDefaultOAuth2AuthorizedClient(true);
//
//        return WebClient.builder()
//                .filter(oauth2Client);
//    }
//}
//
