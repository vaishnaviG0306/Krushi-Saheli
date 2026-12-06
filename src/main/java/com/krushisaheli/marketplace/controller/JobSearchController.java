
package com.krushisaheli.marketplace.controller;

import com.krushisaheli.marketplace.dto.JobResponse;
import com.krushisaheli.marketplace.dto.JobSearchRequest;
import com.krushisaheli.marketplace.service.JobSearchService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobSearchController {

    private final JobSearchService jobSearchService;

    public JobSearchController(JobSearchService jobSearchService) {
        this.jobSearchService = jobSearchService;
    }

    // Search agricultural jobs with filters and pagination
    @GetMapping("/search")
    public ResponseEntity<Page<JobResponse>> searchJobs(
            @ModelAttribute JobSearchRequest request) {

        Page<JobResponse> response =
                jobSearchService.searchJobs(request);

        return ResponseEntity.ok(response);
    }
}
