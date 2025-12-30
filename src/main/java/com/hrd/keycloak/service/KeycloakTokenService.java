package com.hrd.keycloak.service;

import com.hrd.keycloak.model.request.LoginRequest;
import com.hrd.keycloak.model.response.LoginResponse;

public interface KeycloakTokenService {
    LoginResponse login(LoginRequest loginRequest);

    LoginResponse refreshToken(String refreshToken);
}
