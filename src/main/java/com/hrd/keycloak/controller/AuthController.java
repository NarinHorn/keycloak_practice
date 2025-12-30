package com.hrd.keycloak.controller;

import com.hrd.keycloak.base.BaseController;
import com.hrd.keycloak.base.baseResponse.ApiStructureResponse;
import com.hrd.keycloak.model.request.LoginRequest;
import com.hrd.keycloak.model.response.LoginResponse;
import com.hrd.keycloak.service.KeycloakTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController extends BaseController {

    private final KeycloakTokenService keycloakTokenService;

    /**
     * Login endpoint - Authenticates user and returns JWT tokens
     *
     * @param loginRequest User credentials (username and password)
     * @return LoginResponse containing access token and refresh token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiStructureResponse<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = keycloakTokenService.login(loginRequest);
        return response(HttpStatus.OK, "Login successfully", loginResponse);
    }

    /**
     * Refresh token endpoint
     *
     * @param refreshToken The refresh token
     * @return LoginResponse with new tokens
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiStructureResponse<LoginResponse>> refreshToken(@RequestParam String refreshToken) {
        try {
            LoginResponse loginResponse = keycloakTokenService.refreshToken(refreshToken);
            return response(HttpStatus.OK, "Refresh token successfully", loginResponse);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
