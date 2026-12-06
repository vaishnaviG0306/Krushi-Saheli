
package com.krushisaheli.admin.dto;

import jakarta.validation.constraints.NotNull;

public record AdminUserStatusRequest(

        @NotNull(message = "Account status is required")
        Boolean enabled

) {
}
