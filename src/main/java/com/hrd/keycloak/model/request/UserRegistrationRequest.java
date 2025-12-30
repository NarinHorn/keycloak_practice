package com.hrd.keycloak.model.request;

import lombok.Data;

@Data
public class UserRegistrationRequest {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String password;
}
