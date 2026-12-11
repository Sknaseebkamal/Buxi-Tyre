package com.buxi.tyremart.dto;

import java.math.BigDecimal;

public record DashboardView(
        long customers,
        long products,
        long orders,
        long pendingPayments,
        BigDecimal sales
) {
}
