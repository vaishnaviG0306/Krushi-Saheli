
package com.krushisaheli.employment.review;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Submit a review
    @PostMapping
    public ReviewResponse createReview(
            @Valid @RequestBody CreateReviewRequest request,
            Authentication authentication
    ) {
        return reviewService.createReview(
                request,
                authentication.getName()
        );
    }

    // View reviews received by logged-in user
    @GetMapping("/received")
    public List<ReviewResponse> getMyReceivedReviews(
            Authentication authentication
    ) {
        return reviewService.getMyReceivedReviews(
                authentication.getName()
        );
    }

    // View reviews submitted by logged-in user
    @GetMapping("/submitted")
    public List<ReviewResponse> getMySubmittedReviews(
            Authentication authentication
    ) {
        return reviewService.getMySubmittedReviews(
                authentication.getName()
        );
    }

    // Get average rating
    @GetMapping("/my-rating")
    public Double getMyAverageRating(
            Authentication authentication
    ) {
        return reviewService.getMyAverageRating(
                authentication.getName()
        );
    }

    // Get total number of reviews received
    @GetMapping("/my-rating/count")
    public long getMyReviewCount(
            Authentication authentication
    ) {
        return reviewService.getMyReviewCount(
                authentication.getName()
        );
    }
}
