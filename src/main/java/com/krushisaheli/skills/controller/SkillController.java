
package com.krushisaheli.skills.controller;

import com.krushisaheli.skills.dto.SkillRequest;
import com.krushisaheli.skills.dto.SkillResponse;
import com.krushisaheli.skills.service.SkillService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    // Admin: Create a new skill
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public SkillResponse createSkill(
            @Valid @RequestBody SkillRequest request,
            Authentication authentication
    ) {
        return skillService.createSkill(
                request,
                authentication.getName()
        );
    }

    // Get all active skills
    @GetMapping
    public List<SkillResponse> getAllActiveSkills() {
        return skillService.getAllActiveSkills();
    }

    // Search skills by name
    @GetMapping("/search")
    public List<SkillResponse> searchSkills(
            @RequestParam(required = false) String name
    ) {
        return skillService.searchSkills(name);
    }

    // Admin: Activate or deactivate a skill
    @PatchMapping("/{skillId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public SkillResponse updateSkillStatus(
            @PathVariable Long skillId,
            @RequestParam boolean active,
            Authentication authentication
    ) {
        return skillService.updateSkillStatus(
                skillId,
                active,
                authentication.getName()
        );
    }
}
