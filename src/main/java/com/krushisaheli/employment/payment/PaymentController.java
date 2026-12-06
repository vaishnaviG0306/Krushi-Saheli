
package com.krushisaheli.employment.payment;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Farmer creates a payment record
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            Authentication authentication
    ) {
        return paymentService.createPayment(
                request,
                authentication.getName()
        );
    }

    // Farmer marks payment as paid
    @PatchMapping("/{paymentId}/mark-paid")
    public PaymentResponse markPaymentPaid(
            @PathVariable Long paymentId,
            Authentication authentication
    ) {
        return paymentService.markPaymentPaid(
                paymentId,
                authentication.getName()
        );
    }

    // Worker views their payment history
    @GetMapping("/my-payments")
    public List<PaymentResponse> getMyPayments(
            Authentication authentication
    ) {
        return paymentService.getMyPayments(
                authentication.getName()
        );
    }

    // Farmer views payments for their jobs
    @GetMapping("/farmer")
    public List<PaymentResponse> getFarmerPayments(
            Authentication authentication
    ) {
        return paymentService.getFarmerPayments(
                authentication.getName()
        );
    }
}
