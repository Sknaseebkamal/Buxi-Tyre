package com.buxi.tyremart.service;

import com.buxi.tyremart.dto.DashboardView;
import com.buxi.tyremart.dto.PaymentSettingRequest;
import com.buxi.tyremart.dto.PaymentVerificationRequest;
import com.buxi.tyremart.entity.Order;
import com.buxi.tyremart.entity.OrderStatus;
import com.buxi.tyremart.entity.Payment;
import com.buxi.tyremart.entity.PaymentSetting;
import com.buxi.tyremart.entity.PaymentStatus;
import com.buxi.tyremart.entity.Profile;
import com.buxi.tyremart.repository.OrderRepository;
import com.buxi.tyremart.repository.PaymentRepository;
import com.buxi.tyremart.repository.PaymentSettingRepository;
import com.buxi.tyremart.repository.ProductRepository;
import com.buxi.tyremart.repository.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AdminService {
    private final ProfileRepository profileRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentSettingRepository paymentSettingRepository;

    public AdminService(ProfileRepository profileRepository, ProductRepository productRepository,
                        OrderRepository orderRepository, PaymentRepository paymentRepository,
                        PaymentSettingRepository paymentSettingRepository) {
        this.profileRepository = profileRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentSettingRepository = paymentSettingRepository;
    }

    public DashboardView dashboard() {
        List<Order> orders = orderRepository.findAll();
        List<Payment> payments = paymentRepository.findAll();
        BigDecimal sales = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardView(
                profileRepository.count(),
                productRepository.count(),
                orders.size(),
                payments.stream().filter(payment -> payment.getStatus() == PaymentStatus.PENDING).count(),
                sales
        );
    }

    public List<Profile> customers() {
        return profileRepository.findAll();
    }

    public List<Order> orders() {
        return orderRepository.findAll();
    }

    public List<Payment> payments() {
        return paymentRepository.findAll();
    }

    @Transactional
    public Order updateOrderStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        order.setUpdatedAt(OffsetDateTime.now());
        return orderRepository.save(order);
    }

    @Transactional
    public Payment verifyPayment(UUID orderId, UUID adminId, PaymentVerificationRequest request) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        payment.setStatus(request.status());
        payment.setVerifiedBy(adminId);
        payment.setVerifiedAt(OffsetDateTime.now());
        payment.setRejectionReason(request.rejectionReason());
        payment.setUpdatedAt(OffsetDateTime.now());
        paymentRepository.save(payment);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (request.status() == PaymentStatus.VERIFIED) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else if (request.status() == PaymentStatus.REJECTED) {
            order.setStatus(OrderStatus.REJECTED);
        } else if (request.status() == PaymentStatus.COLLECTED) {
            order.setStatus(OrderStatus.DELIVERED);
        }
        order.setUpdatedAt(OffsetDateTime.now());
        orderRepository.save(order);
        return payment;
    }

    public PaymentSetting paymentSetting() {
        return paymentSettingRepository.findById((short) 1)
                .orElseThrow(() -> new IllegalArgumentException("Payment settings not configured"));
    }

    @Transactional
    public PaymentSetting updatePaymentSetting(PaymentSettingRequest request) {
        PaymentSetting setting = paymentSettingRepository.findById((short) 1)
                .orElseGet(() -> {
                    PaymentSetting created = new PaymentSetting();
                    created.setId((short) 1);
                    return created;
                });
        setting.setUpiId(request.upiId());
        setting.setPayeeName(request.payeeName());
        setting.setInstructions(request.instructions());
        setting.setActive(request.active());
        setting.setUpdatedAt(OffsetDateTime.now());
        return paymentSettingRepository.save(setting);
    }
}
