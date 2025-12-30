package com.hrd.keycloak.model.request;

import lombok.Builder;

@Builder
public record LoginRequest(
        String username,
        String password
) {
}
