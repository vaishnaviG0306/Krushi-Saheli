
package com.krushisaheli.employment.completion;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.enums.ApplicationStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmploymentCompletionService {

    private final EmploymentCompletionRepository completionRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public EmploymentCompletionService(
            EmploymentCompletionRepository completionRepository,
            JobApplicationRepository applicationRepository,
            UserRepository userRepository
    ) {
        this.completionRepository = completionRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    // Farmer or worker confirms employment completion
    @Transactional
    public EmploymentCompletionResponse confirmCompletion(
            EmploymentCompletionRequest request,
            String email
    ) {

        User user = getUser(email);

        JobApplication application =
                getAuthorizedApplication(request.applicationId(), user);

        if (application.getStatus() != ApplicationStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Only accepted applications can be completed"
            );
        }

        EmploymentCompletion completion =
                completionRepository
                        .findByApplication_Id(application.getId())
                        .orElseGet(() -> {
                            EmploymentCompletion newCompletion =
                                    new EmploymentCompletion();

                            newCompletion.setApplication(application);

                            return newCompletion;
                        });

        LocalDateTime now = LocalDateTime.now();

        if (user.getRoles().contains(Role.FARMER)) {

            if (completion.getFarmerConfirmedAt() != null) {
                throw new IllegalArgumentException(
                        "Farmer has already confirmed completion"
                );
            }

            completion.setFarmerConfirmedAt(now);

        } else if (user.getRoles().contains(Role.WORKER)) {

            if (completion.getWorkerConfirmedAt() != null) {
                throw new IllegalArgumentException(
                        "Worker has already confirmed completion"
                );
            }

            completion.setWorkerConfirmedAt(now);

        } else {
            throw new IllegalArgumentException(
                    "You are not authorized to confirm completion"
            );
        }

        if (completion.getFarmerConfirmedAt() != null
                && completion.getWorkerConfirmedAt() != null) {

            completion.setStatus(
                    EmploymentCompletionStatus.COMPLETED
            );

            completion.setCompletedAt(now);

        } else if (completion.getFarmerConfirmedAt() != null) {

            completion.setStatus(
                    EmploymentCompletionStatus.FARMER_CONFIRMED
            );

        } else {

            completion.setStatus(
                    EmploymentCompletionStatus.WORKER_CONFIRMED
            );
        }

        EmploymentCompletion saved =
                completionRepository.save(completion);

        return mapToResponse(saved);
    }

    // Worker views their own employment completion history
    @Transactional(readOnly = true)
    public List<EmploymentCompletionResponse> getMyCompletions(
            String email
    ) {

        User worker = getUser(email);

        if (!worker.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only workers can view this history"
            );
        }

        return completionRepository
                .findByApplication_Worker_IdOrderByCreatedAtDesc(
                        worker.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Farmer views completion records for their jobs
    @Transactional(readOnly = true)
    public List<EmploymentCompletionResponse> getMyJobCompletions(
            String email
    ) {

        User farmer = getUser(email);

        if (!farmer.getRoles().contains(Role.FARMER)) {
            throw new IllegalArgumentException(
                    "Only farmers can view this history"
            );
        }

        return completionRepository
                .findByApplication_Job_Farmer_IdOrderByCreatedAtDesc(
                        farmer.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    private JobApplication getAuthorizedApplication(
            Long applicationId,
            User user
    ) {

        if (user.getRoles().contains(Role.FARMER)) {

            return applicationRepository
                    .findByIdAndJob_Farmer_Id(
                            applicationId,
                            user.getId()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Application not found or access denied"
                            )
                    );
        }

        if (user.getRoles().contains(Role.WORKER)) {

            return applicationRepository
                    .findByIdAndWorker_Id(
                            applicationId,
                            user.getId()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Application not found or access denied"
                            )
                    );
        }

        throw new IllegalArgumentException(
                "You are not authorized to perform this operation"
        );
    }

    private EmploymentCompletionResponse mapToResponse(
            EmploymentCompletion completion
    ) {

        JobApplication application = completion.getApplication();

        return new EmploymentCompletionResponse(
                completion.getId(),
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getWorker().getId(),
                application.getWorker().getFullName(),
                application.getJob().getFarmer().getId(),
                application.getJob().getFarmer().getFullName(),
                completion.getStatus(),
                completion.getFarmerConfirmedAt(),
                completion.getWorkerConfirmedAt(),
                completion.getCompletedAt(),
                completion.getCreatedAt()
        );
    }
}
