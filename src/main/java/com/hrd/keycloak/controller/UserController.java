package com.hrd.keycloak.controller;

import com.hrd.keycloak.base.BaseController;
import com.hrd.keycloak.base.baseResponse.ApiStructureResponse;
import com.hrd.keycloak.model.dto.UserDto;
import com.hrd.keycloak.model.request.UserCreateRequest;
import com.hrd.keycloak.model.response.UserResponse;
import com.hrd.keycloak.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/user")
public class UserController extends BaseController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiStructureResponse<List<UserResponse>>> findAll() {
        var users = userService.getAll();
        var userResponses = users.stream()
                .map(this::mapToUserResponse)
                .toList();
        return response(HttpStatus.OK, "All users retrieved successfully", userResponses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiStructureResponse<UserResponse>> findById(@PathVariable String id) {
        var user = userService.getById(id);
        return response(HttpStatus.OK, "User retrieved successfully", mapToUserResponse(user));
    }

    @PostMapping
    public ResponseEntity<ApiStructureResponse<UserResponse>> createUser(@RequestBody UserCreateRequest userCreateRequest) {
        var createdUser = userService.createUser(userCreateRequest);
        return response(HttpStatus.CREATED, "User created successfully", mapToUserResponse(createdUser));
    }

    @PutMapping("/{userId}/assign/role/{roleName}")
    public ResponseEntity<ApiStructureResponse<Void>> assignRoleToUser(@PathVariable String userId, @PathVariable String roleName) {
        userService.assignRole(userId, roleName);
        return response(HttpStatus.OK, "Role assigned to user successfully");
    }

    private UserResponse mapToUserResponse(UserDto userDto) {
        return UserResponse.builder()
                .id(userDto.id())
                .username(userDto.username())
                .email(userDto.email())
                .firstName(userDto.firstName())
                .lastName(userDto.lastName())
                .build();
    }
}
