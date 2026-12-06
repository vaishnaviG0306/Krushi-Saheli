
package com.krushisaheli.employment.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Check whether a user has already reviewed an employment
    boolean existsByApplication_IdAndReviewer_Id(
            Long applicationId,
            Long reviewerId
    );

    // Get reviews received by a user
    List<Review> findByReviewee_IdOrderByCreatedAtDesc(
            Long revieweeId
    );

    // Get reviews submitted by a user
    List<Review> findByReviewer_IdOrderByCreatedAtDesc(
            Long reviewerId
    );

    // Calculate average rating received by a user
    @Query("""
            SELECT AVG(r.rating)
            FROM Review r
            WHERE r.reviewee.id = :revieweeId
            """)
    Double findAverageRatingByRevieweeId(
            @Param("revieweeId") Long revieweeId
    );

    // Count total reviews received by a user
    long countByReviewee_Id(Long revieweeId);

}
