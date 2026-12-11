package com.buxi.tyremart.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartLine(
        UUID productId,
        String name,
        String imageUrl,
        BigDecimal price,
        int quantity,
        BigDecimal lineTotal
) {
}
