
package com.krushisaheli.employment.review;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.employment.completion.EmploymentCompletion;
import com.krushisaheli.employment.completion.EmploymentCompletionRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionStatus;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final JobApplicationRepository applicationRepository;
    private final EmploymentCompletionRepository completionRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            JobApplicationRepository applicationRepository,
            EmploymentCompletionRepository completionRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.applicationRepository = applicationRepository;
        this.completionRepository = completionRepository;
        this.userRepository = userRepository;
    }

    // Submit a review after completed employment
    @Transactional
    public ReviewResponse createReview(
            CreateReviewRequest request,
            String email
    ) {
        User reviewer = getUser(email);

        JobApplication application =
                getAuthorizedApplication(
                        request.applicationId(),
                        reviewer
                );

        EmploymentCompletion completion =
                completionRepository.findByApplication_Id(
                        application.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employment completion record not found"
                        )
                );

        if (completion.getStatus()
                != EmploymentCompletionStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Reviews are allowed only after employment is completed"
            );
        }

        if (reviewRepository.existsByApplication_IdAndReviewer_Id(
                application.getId(),
                reviewer.getId()
        )) {
            throw new IllegalArgumentException(
                    "You have already reviewed this employment"
            );
        }

        User reviewee;
        ReviewType reviewType;

        if (reviewer.getRoles().contains(Role.WORKER)) {

            // Worker reviews the farmer
            reviewee = application.getJob().getFarmer();
            reviewType = ReviewType.FARMER_REVIEW;

        } else if (reviewer.getRoles().contains(Role.FARMER)) {

            // Farmer reviews the worker
            reviewee = application.getWorker();
            reviewType = ReviewType.WORKER_REVIEW;

        } else {
            throw new IllegalArgumentException(
                    "Only farmers and workers can submit reviews"
            );
        }

        Review review = new Review();

        review.setApplication(application);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setReviewType(reviewType);
        review.setRating(request.rating());
        review.setComment(request.comment());

        Review savedReview = reviewRepository.save(review);

        return mapToResponse(savedReview);
    }

    // Get reviews received by the logged-in user
    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReceivedReviews(String email) {

        User user = getUser(email);
        validateReviewRole(user);

        return reviewRepository
                .findByReviewee_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get reviews submitted by the logged-in user
    @Transactional(readOnly = true)
    public List<ReviewResponse> getMySubmittedReviews(String email) {

        User user = getUser(email);
        validateReviewRole(user);

        return reviewRepository
                .findByReviewer_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get average rating of the logged-in user
    @Transactional(readOnly = true)
    public Double getMyAverageRating(String email) {

        User user = getUser(email);
        validateReviewRole(user);

        Double average =
                reviewRepository.findAverageRatingByRevieweeId(
                        user.getId()
                );

        return average != null ? average : 0.0;
    }

    // Get total reviews received by the logged-in user
    @Transactional(readOnly = true)
    public long getMyReviewCount(String email) {

        User user = getUser(email);
        validateReviewRole(user);

        return reviewRepository.countByReviewee_Id(user.getId());
    }

    private JobApplication getAuthorizedApplication(
            Long applicationId,
            User reviewer
    ) {
        if (reviewer.getRoles().contains(Role.FARMER)) {

            return applicationRepository.findByIdAndJob_Farmer_Id(
                    applicationId,
                    reviewer.getId()
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Application not found or access denied"
                    )
            );
        }

        if (reviewer.getRoles().contains(Role.WORKER)) {

            return applicationRepository.findByIdAndWorker_Id(
                    applicationId,
                    reviewer.getId()
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Application not found or access denied"
                    )
            );
        }

        throw new IllegalArgumentException(
                "Only farmers and workers can submit reviews"
        );
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    private void validateReviewRole(User user) {
        if (!user.getRoles().contains(Role.FARMER)
                && !user.getRoles().contains(Role.WORKER)) {
            throw new IllegalArgumentException(
                    "Only farmers and workers can access reviews"
            );
        }
    }

    private ReviewResponse mapToResponse(Review review) {

        JobApplication application = review.getApplication();

        return new ReviewResponse(
                review.getId(),
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getReviewee().getId(),
                review.getReviewee().getFullName(),
                review.getReviewType(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
