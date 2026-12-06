
package com.krushisaheli.admin.dto;

import com.krushisaheli.identity.enums.Role;

import java.time.LocalDateTime;
import java.util.Set;

public record AdminUserResponse(
        Long userId,
        String fullName,
        String email,
        String phoneNumber,
        boolean enabled,
        Set<Role> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
