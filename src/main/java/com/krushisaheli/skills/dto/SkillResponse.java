
package com.krushisaheli.skills.dto;

import java.time.LocalDateTime;

public record SkillResponse(

        Long skillId,

        String name,

        String description,

        boolean active,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
