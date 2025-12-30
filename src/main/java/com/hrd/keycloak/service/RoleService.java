package com.hrd.keycloak.service;

import com.hrd.keycloak.model.dto.RoleDto;

import java.util.List;

public interface RoleService {
    void create(RoleDto roleDto);
    
    List<RoleDto> getAll();
    
    RoleDto getByName(String roleName);
}
