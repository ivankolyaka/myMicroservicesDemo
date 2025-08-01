package com.ivankolyaka.demo.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcReactiveOAuth2UserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Кастомний OIDC User Service для витягування realm ролей з Keycloak
 */
//@Service
public class KeycloakOidcUserService extends OidcReactiveOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(KeycloakOidcUserService.class);

    @Override
    public Mono<OidcUser> loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        // Спочатку викликаємо стандартну логіку
        return super.loadUser(userRequest)
                .map(oidcUser -> {
                    // Витягуємо ролі з access token
                    //Map<String, Object> claims = userRequest.getAccessToken().getClaims();
                    Map<String, Object> claims = userRequest.getIdToken().getClaims();
                    Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());

                    // Додаємо realm roles
                    authorities.addAll(extractRealmRoles(claims));

                    // Створюємо нового користувача з оновленими authorities
                    return new DefaultOidcUser(
                            authorities,
                            oidcUser.getIdToken(),
                            oidcUser.getUserInfo(),
                            "preferred_username" // Keycloak використовує це як username
                    );
                });
    }

    /**
     * Витягує realm ролі з claims
     */
    private Collection<GrantedAuthority> extractRealmRoles(Map<String, Object> claims) {
        Map<String, Object> realmAccess = (Map<String, Object>) claims.get("realm_access");
        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return Collections.emptyList();
        }

        List<String> roles = (List<String>) realmAccess.get("roles");
        logger.debug("Extracted roles list: {}", roles);
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toSet());
    }
}