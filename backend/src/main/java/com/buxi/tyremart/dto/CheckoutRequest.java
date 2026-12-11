package com.buxi.tyremart.dto;

import com.buxi.tyremart.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CheckoutRequest(
        @NotNull UUID addressId,
        @NotNull PaymentMethod paymentMethod,
        String utr,
        String proofUrl,
        String notes
) {
}
