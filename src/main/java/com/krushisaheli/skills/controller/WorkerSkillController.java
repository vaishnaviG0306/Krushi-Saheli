
package com.krushisaheli.skills.controller;

import com.krushisaheli.skills.dto.SkillResponse;
import com.krushisaheli.skills.dto.UpdateWorkerSkillsRequest;
import com.krushisaheli.skills.service.WorkerSkillService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workers/skills")
public class WorkerSkillController {

    private final WorkerSkillService workerSkillService;

    public WorkerSkillController(
            WorkerSkillService workerSkillService
    ) {
        this.workerSkillService = workerSkillService;
    }

    // Worker: Add or replace selected skills
    @PutMapping
    @PreAuthorize("hasRole('WORKER')")
    public List<SkillResponse> updateMySkills(
            @Valid @RequestBody UpdateWorkerSkillsRequest request,
            Authentication authentication
    ) {
        return workerSkillService.updateMySkills(
                request,
                authentication.getName()
        );
    }

    // Worker: Get my selected skills
    @GetMapping
    @PreAuthorize("hasRole('WORKER')")
    public List<SkillResponse> getMySkills(
            Authentication authentication
    ) {
        return workerSkillService.getMySkills(
                authentication.getName()
        );
    }
}
