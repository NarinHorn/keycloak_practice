package com.hrd.keycloak.config;

import lombok.RequiredArgsConstructor;
import org.keycloak.OAuth2Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;

@RequiredArgsConstructor
@Configuration
public class KeycloakAdminConfig {

    private final KeycloakPropertiesConfig propertiesConfig;

    @Bean
    public Keycloak keycloak(){
        return KeycloakBuilder.builder()
                .serverUrl(propertiesConfig.getEndpoint())
                .realm(propertiesConfig.getRealm())
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(propertiesConfig.getApplication().getClientId())
                .clientSecret(propertiesConfig.getApplication().getClientSecret())
                .build();
    }
}
