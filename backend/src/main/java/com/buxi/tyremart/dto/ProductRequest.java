package com.buxi.tyremart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        UUID categoryId,
        @NotBlank String name,
        @NotBlank String slug,
        String brand,
        String description,
        String size,
        String vehicleType,
        @DecimalMin("0.0") BigDecimal price,
        @Min(0) int stock,
        @Min(0) int lowStockThreshold,
        String imageUrl,
        boolean active
) {
}
