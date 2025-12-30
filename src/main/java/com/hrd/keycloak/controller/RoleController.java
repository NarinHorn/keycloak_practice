package com.hrd.keycloak.controller;

import com.hrd.keycloak.base.BaseController;
import com.hrd.keycloak.base.baseResponse.ApiStructureResponse;
import com.hrd.keycloak.model.dto.RoleDto;
import com.hrd.keycloak.service.RoleService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/role")
public class RoleController extends BaseController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public ResponseEntity<ApiStructureResponse<List<RoleDto>>> findAll() {
        var roles = roleService.getAll();
        return response(HttpStatus.OK, "All roles retrieve successfully", roles);
    }

    @PostMapping
    public ResponseEntity<ApiStructureResponse<Void>> createRole(@RequestBody RoleDto roleDto) {
        roleService.create(roleDto);
        return response(HttpStatus.CREATED, "User has been created successfully");
    }
}
