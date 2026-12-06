
package com.krushisaheli.skills.service;

import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import com.krushisaheli.skills.dto.SkillResponse;
import com.krushisaheli.skills.dto.UpdateWorkerSkillsRequest;
import com.krushisaheli.skills.entity.Skill;
import com.krushisaheli.skills.entity.WorkerSkill;
import com.krushisaheli.skills.repository.SkillRepository;
import com.krushisaheli.skills.repository.WorkerSkillRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class WorkerSkillService {

    private final WorkerSkillRepository workerSkillRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public WorkerSkillService(
            WorkerSkillRepository workerSkillRepository,
            SkillRepository skillRepository,
            UserRepository userRepository
    ) {
        this.workerSkillRepository = workerSkillRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // Worker: Add or replace selected skills
    public List<SkillResponse> updateMySkills(
            UpdateWorkerSkillsRequest request,
            String email
    ) {

        User worker = getWorker(email);

        List<Long> requestedIds = request.skillIds();

        Set<Long> uniqueIds = new LinkedHashSet<>(requestedIds);

        if (uniqueIds.size() != requestedIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate skill IDs are not allowed"
            );
        }

        List<Skill> skills = skillRepository.findAllById(uniqueIds);

        if (skills.size() != uniqueIds.size()) {
            throw new IllegalArgumentException(
                    "One or more skills do not exist"
            );
        }

        boolean hasInactiveSkill = skills.stream()
                .anyMatch(skill -> !skill.isActive());

        if (hasInactiveSkill) {
            throw new IllegalArgumentException(
                    "Inactive skills cannot be selected"
            );
        }

        // Remove previous selections
        workerSkillRepository.deleteByWorker_Id(worker.getId());

        // Save new selections
        List<WorkerSkill> workerSkills = skills.stream()
                .map(skill -> {
                    WorkerSkill workerSkill = new WorkerSkill();
                    workerSkill.setWorker(worker);
                    workerSkill.setSkill(skill);
                    return workerSkill;
                })
                .toList();

        workerSkillRepository.saveAll(workerSkills);

        return skills.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Worker: Get my selected skills
    @Transactional(readOnly = true)
    public List<SkillResponse> getMySkills(String email) {

        User worker = getWorker(email);

        return workerSkillRepository.findByWorker_Id(worker.getId())
                .stream()
                .map(WorkerSkill::getSkill)
                .map(this::mapToResponse)
                .toList();
    }

    // Verify that the logged-in user is a worker
    private User getWorker(String email) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found")
        );

        if (!user.getRoles().contains(Role.WORKER)) {
            throw new AccessDeniedException(
                    "Only workers can manage their skills"
            );
        }

        return user;
    }

    // Convert Skill entity to response DTO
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
