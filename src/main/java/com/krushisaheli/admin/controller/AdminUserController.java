
package com.krushisaheli.admin.controller;

import com.krushisaheli.admin.dto.AdminUserResponse;
import com.krushisaheli.admin.dto.AdminUserStatusRequest;
import com.krushisaheli.admin.service.AdminUserService;
import com.krushisaheli.identity.enums.Role;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    // Get users by role
    @GetMapping("/role/{role}")
    public ResponseEntity<List<AdminUserResponse>> getUsersByRole(
            @PathVariable Role role) {

        return ResponseEntity.ok(
                adminUserService.getUsersByRole(role)
        );
    }

    // Get user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminUserService.getUserById(userId)
        );
    }

    // Activate or deactivate user
    @PatchMapping("/{userId}/status")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserStatusRequest request) {

        return ResponseEntity.ok(
                adminUserService.updateUserStatus(
                        userId,
                        request.enabled()
                )
        );
    }
}
