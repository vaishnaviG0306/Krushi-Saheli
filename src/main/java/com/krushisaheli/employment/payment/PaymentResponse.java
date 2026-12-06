
package com.krushisaheli.employment.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long paymentId,

        Long applicationId,

        Long jobId,

        String jobTitle,

        Long farmerId,

        String farmerName,

        Long workerId,

        String workerName,

        BigDecimal amount,

        PaymentStatus status,

        PaymentMethod paymentMethod,

        LocalDateTime paymentDate,

        String transactionReference,

        String notes,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
