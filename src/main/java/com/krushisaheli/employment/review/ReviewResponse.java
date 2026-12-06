
package com.krushisaheli.employment.review;

import java.time.LocalDateTime;

public record ReviewResponse(

        Long reviewId,

        Long applicationId,

        Long jobId,

        String jobTitle,

        Long reviewerId,

        String reviewerName,

        Long revieweeId,

        String revieweeName,

        ReviewType reviewType,

        Integer rating,

        String comment,

        LocalDateTime createdAt

) {
}
