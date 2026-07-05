package com.bookstore.controller;

import com.bookstore.dto.request.LoginRequest;
import com.bookstore.dto.request.UserRequest;
import com.bookstore.dto.response.UserResponse;
import com.bookstore.service.UserService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for registration, login, profile management and administrative listing")
public class UserController {

    private final UserService userService;
    private final AuthUtil authUtil;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user with CUSTOMER or ADMIN role, pre-allocating an empty Cart and Wishlist.")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody UserRequest userRequest) {
        UserResponse response = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Log in a user", description = "Authenticates credentials and returns user details. Use credentials in subsequent headers simulation.")
    public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        UserResponse response = userService.loginUser(loginRequest);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile details", description = "Retrieve personal profile details. Requires either ADMIN role or matching user ID.")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {
        
        authUtil.validateOwnerOrAdmin(id, headerUserId, headerUserRole);
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User profile fetched successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile", description = "Updates personal contact details. Requires either ADMIN role or matching user ID.")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest userRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {
        
        authUtil.validateOwnerOrAdmin(id, headerUserId, headerUserRole);
        UserResponse response = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hard delete user profile", description = "Deletes a user record along with their associated cart/wishlist. Admin only.")
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {
        
        authUtil.validateAdmin(headerUserRole);
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @GetMapping
    @Operation(summary = "List all users", description = "Retrieves all registered users in the database. Admin only.")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {
        
        authUtil.validateAdmin(headerUserRole);
        List<UserResponse> list = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("All users fetched successfully", list));
    }
}
