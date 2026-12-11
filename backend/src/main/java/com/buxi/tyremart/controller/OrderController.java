package com.buxi.tyremart.controller;

import com.buxi.tyremart.dto.CheckoutRequest;
import com.buxi.tyremart.dto.OrderView;
import com.buxi.tyremart.entity.Order;
import com.buxi.tyremart.security.AuthUtils;
import com.buxi.tyremart.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Order checkout(Authentication authentication, @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(AuthUtils.userId(authentication), request);
    }

    @GetMapping
    public List<OrderView> myOrders(Authentication authentication) {
        return orderService.myOrders(AuthUtils.userId(authentication));
    }

    @GetMapping("/{orderId}")
    public OrderView order(Authentication authentication, @PathVariable UUID orderId) {
        return orderService.order(AuthUtils.userId(authentication), orderId);
    }
}
