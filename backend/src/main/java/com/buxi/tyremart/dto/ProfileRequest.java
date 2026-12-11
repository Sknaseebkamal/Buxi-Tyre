package com.buxi.tyremart.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfileRequest(
        @NotBlank String fullName,
        String phone
) {
}
