package com.hrd.keycloak.service;

import com.hrd.keycloak.config.KeycloakPropertiesConfig;
import com.hrd.keycloak.exceptions.CreationException;
import com.hrd.keycloak.exceptions.ResourceAlreadyExistsException;
import com.hrd.keycloak.model.dto.UserDto;
import com.hrd.keycloak.model.request.UserCreateRequest;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final Keycloak keycloak;
    private final KeycloakPropertiesConfig propertiesConfig;

    public UserServiceImpl(Keycloak keycloak, KeycloakPropertiesConfig propertiesConfig) {
        this.keycloak = keycloak;
        this.propertiesConfig = propertiesConfig;
    }

    private UsersResource usersResourceInstance() {
        return keycloak.realm(propertiesConfig.getRealm()).users();
    }

    private UserDto mapToUserDto(UserRepresentation userRepresentation) {
        return UserDto.builder()
                .id(userRepresentation.getId())
                .username(userRepresentation.getUsername())
                .email(userRepresentation.getEmail())
                .firstName(userRepresentation.getFirstName())
                .lastName(userRepresentation.getLastName())
                .build();
    }

    @Override
    public List<UserDto> getAll() {
        return usersResourceInstance().list().stream().map(this::mapToUserDto).toList();
    }

    @Override
    public List<UserDto> getByUsername(String username) {
        return usersResourceInstance()
                .search(username).stream().map(this::mapToUserDto).toList();
    }

    @Override
    public UserDto getById(String id) {
        var user = usersResourceInstance()
                .get(id)
                .toRepresentation();

        return mapToUserDto(user);
    }

    @Override
    public void assignRole(String userId, String roleName) {
        var roleRepresentation = keycloak.realm(propertiesConfig.getRealm()).roles().get(roleName).toRepresentation();
        usersResourceInstance()
                .get(userId)
                .roles()
                .realmLevel()
                .add(Collections.singletonList(roleRepresentation));
    }

    @Override
    public UserDto createUser(UserCreateRequest userCreateRequest){
        var user = buildUserRepresentation(userCreateRequest);

        try (Response response = usersResourceInstance().create(user)) {
            int statusCode = response.getStatus();
            switch (statusCode) {
                case 201 -> {
                    log.info("User {} successfully created in Keycloak", userCreateRequest.username());
                    // Extract user ID from response location header
                    String location = response.getLocation().toString();
                    String userId = location.substring(location.lastIndexOf('/') + 1);
                    
                    // Fetch the created user to get complete information
                    var createdUser = usersResourceInstance().get(userId).toRepresentation();
                    return mapToUserDto(createdUser);
                }
                case 409 -> {
                    log.error("Duplicate user {}", userCreateRequest.username());
                    throw new ResourceAlreadyExistsException(userCreateRequest.username());
                }
                default -> {
                    // Read error response body from Keycloak
                    String errorMessage = "Unknown error";
                    try {
                        if (response.hasEntity()) {
                            errorMessage = response.readEntity(String.class);
                            log.error("Keycloak error response: {}", errorMessage);
                        }
                    } catch (Exception e) {
                        log.warn("Could not read error response body", e);
                    }
                    log.error("Error creating user: status code {}, message: {}", statusCode, errorMessage);
                    throw new CreationException(MessageFormat.format("Error creating user: {0} (status code {1})", errorMessage, statusCode));
                }
            }
        } catch (ProcessingException e) {
            log.error("Error creating user in Keycloak", e);
            throw new CreationException("Error creating user: " + e.getMessage());
        }
    }

    private UserRepresentation buildUserRepresentation(UserCreateRequest userCreateRequest) {
        UserRepresentation userRepresentation = new UserRepresentation();
        
        // Set username (trim whitespace, Keycloak may not allow spaces)
        String username = userCreateRequest.username() != null ? userCreateRequest.username().trim() : null;
        userRepresentation.setUsername(username);
        
        // Set email
        userRepresentation.setEmail(userCreateRequest.email());
        
        // Set name fields
        userRepresentation.setFirstName(userCreateRequest.firstName());
        userRepresentation.setLastName(userCreateRequest.lastName());
        
        // Set credentials (password)
        if (userCreateRequest.password() != null && !userCreateRequest.password().isEmpty()) {
            userRepresentation.setCredentials(Collections.singletonList(buildCredentialRepresentation(userCreateRequest.password())));
        }
        
        // Enable user
        userRepresentation.setEnabled(true);
        
        // Email verification - set to false initially, let Keycloak handle verification flow
        userRepresentation.setEmailVerified(false);

        return userRepresentation;
    }

    private CredentialRepresentation buildCredentialRepresentation(String password) {
        CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
        credentialRepresentation.setTemporary(false);
        credentialRepresentation.setType(CredentialRepresentation.PASSWORD);
        credentialRepresentation.setValue(password);
        return credentialRepresentation;
    }
}
