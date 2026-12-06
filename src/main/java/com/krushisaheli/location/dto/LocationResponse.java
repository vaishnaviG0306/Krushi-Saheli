
package com.krushisaheli.location.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LocationResponse(

        Long locationId,

        String village,

        String district,

        String state,

        String pinCode,

        BigDecimal latitude,

        BigDecimal longitude,

        boolean active,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
