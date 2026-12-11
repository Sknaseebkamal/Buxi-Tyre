package com.buxi.tyremart.service;

import com.buxi.tyremart.dto.CheckoutRequest;
import com.buxi.tyremart.dto.OrderView;
import com.buxi.tyremart.entity.Address;
import com.buxi.tyremart.entity.Cart;
import com.buxi.tyremart.entity.CartItem;
import com.buxi.tyremart.entity.Order;
import com.buxi.tyremart.entity.OrderItem;
import com.buxi.tyremart.entity.OrderStatus;
import com.buxi.tyremart.entity.Payment;
import com.buxi.tyremart.entity.PaymentMethod;
import com.buxi.tyremart.entity.PaymentStatus;
import com.buxi.tyremart.entity.Product;
import com.buxi.tyremart.repository.AddressRepository;
import com.buxi.tyremart.repository.CartItemRepository;
import com.buxi.tyremart.repository.CartRepository;
import com.buxi.tyremart.repository.OrderItemRepository;
import com.buxi.tyremart.repository.OrderRepository;
import com.buxi.tyremart.repository.PaymentRepository;
import com.buxi.tyremart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(AddressRepository addressRepository, CartRepository cartRepository,
                        CartItemRepository cartItemRepository, ProductRepository productRepository,
                        OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        PaymentRepository paymentRepository) {
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Order checkout(UUID profileId, CheckoutRequest request) {
        Address address = addressRepository.findById(request.addressId())
                .filter(value -> value.getProfileId().equals(profileId))
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        Cart cart = cartRepository.findByProfileId(profileId)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty"));
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }
        if (request.paymentMethod() == PaymentMethod.UPI
                && (request.utr() == null || request.utr().isBlank())
                && (request.proofUrl() == null || request.proofUrl().isBlank())) {
            throw new IllegalArgumentException("UPI payment requires a UTR or payment proof");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new IllegalArgumentException("Product unavailable"));
            if (item.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        OffsetDateTime now = OffsetDateTime.now();
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setOrderNumber(orderNumber());
        order.setProfileId(profileId);
        order.setAddressId(address.getId());
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentMethod(request.paymentMethod());
        order.setSubtotal(subtotal);
        order.setDeliveryFee(BigDecimal.ZERO);
        order.setTotal(subtotal);
        order.setNotes(request.notes());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId()).orElseThrow();
            OrderItem orderItem = new OrderItem();
            orderItem.setId(UUID.randomUUID());
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItemRepository.save(orderItem);

            product.setStock(product.getStock() - cartItem.getQuantity());
            product.setUpdatedAt(now);
            productRepository.save(product);
        }

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID());
        payment.setOrderId(order.getId());
        payment.setMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setUtr(request.utr());
        payment.setProofUrl(request.proofUrl());
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);
        paymentRepository.save(payment);

        cartItemRepository.deleteAll(cartItems);
        return order;
    }

    public List<OrderView> myOrders(UUID profileId) {
        return orderRepository.findByProfileIdOrderByCreatedAtDesc(profileId).stream()
                .map(order -> new OrderView(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    public OrderView order(UUID profileId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(value -> value.getProfileId().equals(profileId))
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return new OrderView(order, orderItemRepository.findByOrderId(order.getId()));
    }

    private String orderNumber() {
        String date = OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int suffix = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "BTM-" + date + "-" + suffix;
    }
}
