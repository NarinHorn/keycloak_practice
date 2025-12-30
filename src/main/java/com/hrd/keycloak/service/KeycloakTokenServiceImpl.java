package com.hrd.keycloak.service;

import com.hrd.keycloak.config.KeycloakPropertiesConfig;
import com.hrd.keycloak.exceptions.UnauthorizedException;
import com.hrd.keycloak.model.request.LoginRequest;
import com.hrd.keycloak.model.response.LoginResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Service
public class KeycloakTokenServiceImpl implements KeycloakTokenService {

    private final KeycloakPropertiesConfig propertiesConfig;
    private final RestTemplate restTemplate;

    public KeycloakTokenServiceImpl(KeycloakPropertiesConfig propertiesConfig) {
        this.propertiesConfig = propertiesConfig;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Authenticates user with Keycloak and returns tokens
     *
     * @param loginRequest User credentials
     * @return LoginResponse with access token and refresh token
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                propertiesConfig.getEndpoint(),
                propertiesConfig.getRealm());

        // Prepare request headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // Prepare request body (form data)
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", propertiesConfig.getApplication().getClientId());
        body.add("client_secret", propertiesConfig.getApplication().getClientSecret());
        body.add("username", loginRequest.username());
        body.add("password", loginRequest.password());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            // Make request to Keycloak
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    tokenUrl,
                    request,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> tokenResponse = response.getBody();

                return LoginResponse.builder()
                        .accessToken((String) tokenResponse.get("access_token"))
                        .refreshToken((String) tokenResponse.get("refresh_token"))
                        .tokenType((String) tokenResponse.get("token_type"))
                        .expiresIn(((Number) tokenResponse.get("expires_in")).longValue())
                        .scope((String) tokenResponse.get("scope"))
                        .build();
            } else {
                // Log the actual response status
                log.error("Keycloak returned status: {}", response.getStatusCode());
                throw new UnauthorizedException("Failed to authenticate with Keycloak. Status: " + response.getStatusCode());
            }
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // Handle connection errors
            log.error("Cannot connect to Keycloak: {}", e.getMessage());
            throw new UnauthorizedException("Cannot connect to Keycloak server. Please check if Keycloak is running.");
        } catch (Exception e) {
            // Handle other exceptions
            log.error("Error during login: {}", e.getMessage(), e);
            throw new UnauthorizedException("Authentication failed: " + e.getMessage());
        }
    }

    /**
     * Refreshes access token using refresh token
     *
     * @param refreshToken The refresh token
     * @return LoginResponse with new tokens
     */
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                propertiesConfig.getEndpoint(),
                propertiesConfig.getRealm());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("client_id", propertiesConfig.getApplication().getClientId());
        body.add("client_secret", propertiesConfig.getApplication().getClientSecret());
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    tokenUrl,
                    request,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> tokenResponse = response.getBody();

                return LoginResponse.builder()
                        .accessToken((String) tokenResponse.get("access_token"))
                        .refreshToken((String) tokenResponse.get("refresh_token"))
                        .tokenType((String) tokenResponse.get("token_type"))
                        .expiresIn(((Number) tokenResponse.get("expires_in")).longValue())
                        .scope((String) tokenResponse.get("scope"))
                        .build();
            } else {
                throw new UnauthorizedException("Failed to refresh token");
            }
        } catch (Exception e) {
            log.error("Error refreshing token: {}", e.getMessage());
            throw new UnauthorizedException("Token refresh failed");
        }
    }
}
