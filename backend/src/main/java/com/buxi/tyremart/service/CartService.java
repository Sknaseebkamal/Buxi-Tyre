package com.buxi.tyremart.service;

import com.buxi.tyremart.dto.CartItemRequest;
import com.buxi.tyremart.dto.CartLine;
import com.buxi.tyremart.entity.Cart;
import com.buxi.tyremart.entity.CartItem;
import com.buxi.tyremart.entity.Product;
import com.buxi.tyremart.repository.CartItemRepository;
import com.buxi.tyremart.repository.CartRepository;
import com.buxi.tyremart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public List<CartLine> cart(UUID profileId) {
        return cartRepository.findByProfileId(profileId)
                .map(cart -> cartItemRepository.findByCartId(cart.getId()))
                .orElse(List.of())
                .stream()
                .map(this::toLine)
                .toList();
    }

    @Transactional
    public void add(UUID profileId, CartItemRequest request) {
        Product product = productRepository.findById(request.productId())
                .filter(Product::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (product.getStock() < request.quantity()) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        Cart cart = getOrCreateCart(profileId);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setId(UUID.randomUUID());
                    created.setCartId(cart.getId());
                    created.setProductId(product.getId());
                    created.setQuantity(0);
                    return created;
                });
        int quantity = item.getQuantity() + request.quantity();
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void update(UUID profileId, UUID productId, int quantity) {
        Cart cart = getOrCreateCart(profileId);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void remove(UUID profileId, UUID productId) {
        Cart cart = getOrCreateCart(profileId);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        cartItemRepository.delete(item);
    }

    @Transactional
    public void clear(UUID profileId) {
        cartRepository.findByProfileId(profileId)
                .ifPresent(cart -> cartItemRepository.deleteAll(cartItemRepository.findByCartId(cart.getId())));
    }

    private Cart getOrCreateCart(UUID profileId) {
        return cartRepository.findByProfileId(profileId).orElseGet(() -> {
            Cart created = new Cart();
            created.setId(UUID.randomUUID());
            created.setProfileId(profileId);
            created.setCreatedAt(OffsetDateTime.now());
            created.setUpdatedAt(OffsetDateTime.now());
            return cartRepository.save(created);
        });
    }

    private CartLine toLine(CartItem item) {
        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        return new CartLine(
                product.getId(),
                product.getName(),
                product.getImageUrl(),
                product.getPrice(),
                item.getQuantity(),
                product.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity()))
        );
    }
}
