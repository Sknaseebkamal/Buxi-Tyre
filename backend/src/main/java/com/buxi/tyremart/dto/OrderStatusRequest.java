package com.buxi.tyremart.dto;

import com.buxi.tyremart.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {
}
