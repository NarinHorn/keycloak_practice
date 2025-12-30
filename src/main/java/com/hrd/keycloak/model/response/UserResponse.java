package com.hrd.keycloak.model.response;

import lombok.Builder;

@Builder
public record UserResponse(
        String id,
        String username,
        String email,
        String firstName,
        String lastName
) {
}

