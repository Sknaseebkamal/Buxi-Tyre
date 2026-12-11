package com.buxi.tyremart.dto;

import com.buxi.tyremart.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record PaymentVerificationRequest(
        @NotNull PaymentStatus status,
        String rejectionReason
) {
}
