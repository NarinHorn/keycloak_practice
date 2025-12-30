package com.hrd.keycloak.model.request;

import lombok.Builder;

@Builder
public record UserCreateRequest(
        String username,
        String email,
        String firstName,
        String lastName,
        String password
) {
}

