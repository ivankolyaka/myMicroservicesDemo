// це вже реалізовано в спрінг клауд, тому видаляємо

//package com.ivankolyaka.demo.gateway.filter;
//
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
//import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
//import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
///**
// * Фільтр для передачі OAuth2 токена до downstream сервісів.
// * Автоматично додає Authorization header з Bearer токеном
// */
//@Component
//public class TokenRelayGatewayFilterFactory extends AbstractGatewayFilterFactory<Object> {
//
//    private final ReactiveOAuth2AuthorizedClientService authorizedClientService;
//
//    public TokenRelayGatewayFilterFactory(ReactiveOAuth2AuthorizedClientService authorizedClientService) {
//        this.authorizedClientService = authorizedClientService;
//    }
//
//    @Override
//    public GatewayFilter apply(Object config) {
//        return (exchange, chain) -> exchange.getPrincipal()
//                .cast(Authentication.class)
//                .flatMap(authentication -> {
//                    if (authentication instanceof OAuth2AuthenticationToken) {
//                        OAuth2AuthenticationToken oAuth2Authentication = (OAuth2AuthenticationToken) authentication;
//
//                        return authorizedClientService.loadAuthorizedClient(
//                                        oAuth2Authentication.getAuthorizedClientRegistrationId(),
//                                        oAuth2Authentication.getName()
//                                ).map(OAuth2AuthorizedClient::getAccessToken)
//                                .map(accessToken -> {
//                                    ServerWebExchange mutatedExchange = exchange.mutate()
//                                            .request(r -> r.header("Authorization", "Bearer " + accessToken.getTokenValue()))
//                                            .build();
//                                    return mutatedExchange;
//                                })
//                                .defaultIfEmpty(exchange)
//                                .flatMap(chain::filter);
//                    }
//                    return chain.filter(exchange);
//                })
//                .switchIfEmpty(chain.filter(exchange));
//    }
//}
//
