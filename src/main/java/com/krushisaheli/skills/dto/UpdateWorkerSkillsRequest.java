
package com.krushisaheli.skills.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateWorkerSkillsRequest(

        @NotNull(message = "Skill IDs are required")
        @NotEmpty(message = "Select at least one skill")
        List<@NotNull(message = "Skill ID cannot be null") Long> skillIds

) {
}
