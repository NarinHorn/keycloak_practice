package com.hrd.keycloak.service;

import com.hrd.keycloak.model.dto.UserDto;
import com.hrd.keycloak.model.request.UserCreateRequest;

import java.util.List;

public interface UserService {
    List<UserDto> getAll();
    
    List<UserDto> getByUsername(String username);
    
    UserDto getById(String id);
    
    void assignRole(String userId, String roleName);
    
    UserDto createUser(UserCreateRequest userCreateRequest);
}
