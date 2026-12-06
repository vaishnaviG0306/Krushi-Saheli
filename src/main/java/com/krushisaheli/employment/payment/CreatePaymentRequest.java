
package com.krushisaheli.employment.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePaymentRequest(

        @NotNull(message = "Application ID is required")
        Long applicationId,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
        String transactionReference,

        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        String notes

) {
}
