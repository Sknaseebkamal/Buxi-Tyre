package com.buxi.tyremart.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentSettingRequest(
        @NotBlank String upiId,
        @NotBlank String payeeName,
        String instructions,
        boolean active
) {
}
