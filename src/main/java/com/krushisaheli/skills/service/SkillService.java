
package com.krushisaheli.skills.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.skills.dto.SkillRequest;
import com.krushisaheli.skills.dto.SkillResponse;
import com.krushisaheli.skills.entity.Skill;
import com.krushisaheli.skills.repository.SkillRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(
            SkillRepository skillRepository,
            UserRepository userRepository
    ) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // Admin: Create a new agricultural skill
    public SkillResponse createSkill(SkillRequest request, String email) {

        verifyAdmin(email);

        String name = request.name().trim();

        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "This skill already exists"
            );
        }

        Skill skill = new Skill();
        skill.setName(name);
        skill.setDescription(
                request.description() == null
                        ? null
                        : request.description().trim()
        );
        skill.setActive(true);

        return mapToResponse(skillRepository.save(skill));
    }

    // Get all active skills
    @Transactional(readOnly = true)
    public List<SkillResponse> getAllActiveSkills() {

        return skillRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Search active skills by name
    @Transactional(readOnly = true)
    public List<SkillResponse> searchSkills(String name) {

        if (name == null || name.isBlank()) {
            return getAllActiveSkills();
        }

        return skillRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(name.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: Activate or deactivate a skill
    public SkillResponse updateSkillStatus(
            Long skillId,
            boolean active,
            String email
    ) {

        verifyAdmin(email);

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Skill not found")
                );

        skill.setActive(active);

        return mapToResponse(skillRepository.save(skill));
    }

    // Verify administrator access
    private void verifyAdmin(String email) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found")
        );

        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new AccessDeniedException(
                    "Only administrators can manage skills"
            );
        }
    }

    // Convert entity to response DTO
    private SkillResponse mapToResponse(Skill skill) {

        return new SkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getDescription(),
                skill.isActive(),
                skill.getCreatedAt(),
                skill.getUpdatedAt()
        );
    }
}
