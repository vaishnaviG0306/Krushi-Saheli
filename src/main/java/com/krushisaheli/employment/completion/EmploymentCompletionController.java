
package com.krushisaheli.employment.completion;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employment-completion")
public class EmploymentCompletionController {

    private final EmploymentCompletionService completionService;

    public EmploymentCompletionController(
            EmploymentCompletionService completionService
    ) {
        this.completionService = completionService;
    }

    // Farmer or worker confirms completion
    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.OK)
    public EmploymentCompletionResponse confirmCompletion(
            @Valid @RequestBody EmploymentCompletionRequest request,
            Authentication authentication
    ) {

        return completionService.confirmCompletion(
                request,
                authentication.getName()
        );
    }

    // Worker views their completion history
    @GetMapping("/my-completions")
    public List<EmploymentCompletionResponse> getMyCompletions(
            Authentication authentication
    ) {

        return completionService.getMyCompletions(
                authentication.getName()
        );
    }

    // Farmer views completion records for their jobs
    @GetMapping("/farmer")
    public List<EmploymentCompletionResponse> getFarmerCompletions(
            Authentication authentication
    ) {

        return completionService.getMyJobCompletions(
                authentication.getName()
        );
    }
}
