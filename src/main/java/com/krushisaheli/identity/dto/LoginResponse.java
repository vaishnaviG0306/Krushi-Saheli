
package com.krushisaheli.identity.dto;

import com.krushisaheli.identity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String accessToken;

    private String tokenType;

    private Long userId;

    private String fullName;

    private String email;

    private Set<Role> roles;
}
