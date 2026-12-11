package com.buxi.tyremart.controller;

import com.buxi.tyremart.dto.CartItemRequest;
import com.buxi.tyremart.dto.CartLine;
import com.buxi.tyremart.security.AuthUtils;
import com.buxi.tyremart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartLine> cart(Authentication authentication) {
        return cartService.cart(AuthUtils.userId(authentication));
    }

    @PostMapping
    public void add(Authentication authentication, @Valid @RequestBody CartItemRequest request) {
        cartService.add(AuthUtils.userId(authentication), request);
    }

    @PutMapping("/{productId}")
    public void update(Authentication authentication, @PathVariable UUID productId,
                       @Valid @RequestBody CartItemRequest request) {
        cartService.update(AuthUtils.userId(authentication), productId, request.quantity());
    }

    @DeleteMapping("/{productId}")
    public void remove(Authentication authentication, @PathVariable UUID productId) {
        cartService.remove(AuthUtils.userId(authentication), productId);
    }
}
