package com.buxi.tyremart.controller;

import com.buxi.tyremart.dto.CategoryRequest;
import com.buxi.tyremart.dto.DashboardView;
import com.buxi.tyremart.dto.OrderStatusRequest;
import com.buxi.tyremart.dto.PaymentSettingRequest;
import com.buxi.tyremart.dto.PaymentVerificationRequest;
import com.buxi.tyremart.dto.ProductRequest;
import com.buxi.tyremart.entity.Category;
import com.buxi.tyremart.entity.Order;
import com.buxi.tyremart.entity.Payment;
import com.buxi.tyremart.entity.PaymentSetting;
import com.buxi.tyremart.entity.Product;
import com.buxi.tyremart.entity.Profile;
import com.buxi.tyremart.security.AuthUtils;
import com.buxi.tyremart.service.AdminService;
import com.buxi.tyremart.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final CatalogService catalogService;
    private final AdminService adminService;

    public AdminController(CatalogService catalogService, AdminService adminService) {
        this.catalogService = catalogService;
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public DashboardView dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalogService.allCategories();
    }

    @GetMapping("/products")
    public List<Product> products() {
        return catalogService.allProducts();
    }

    @GetMapping("/customers")
    public List<Profile> customers() {
        return adminService.customers();
    }

    @GetMapping("/orders")
    public List<Order> orders() {
        return adminService.orders();
    }

    @PatchMapping("/orders/{orderId}/status")
    public Order status(@PathVariable UUID orderId, @Valid @RequestBody OrderStatusRequest request) {
        return adminService.updateOrderStatus(orderId, request.status());
    }

    @GetMapping("/payments")
    public List<Payment> payments() {
        return adminService.payments();
    }

    @PatchMapping("/payments/{orderId}")
    public Payment verify(Authentication authentication, @PathVariable UUID orderId,
                          @Valid @RequestBody PaymentVerificationRequest request) {
        return adminService.verifyPayment(orderId, AuthUtils.userId(authentication), request);
    }

    @GetMapping("/payment-settings")
    public PaymentSetting paymentSetting() {
        return adminService.paymentSetting();
    }

    @PutMapping("/payment-settings")
    public PaymentSetting updatePaymentSetting(@Valid @RequestBody PaymentSettingRequest request) {
        return adminService.updatePaymentSetting(request);
    }

    @PostMapping("/categories")
    public Category createCategory(@Valid @RequestBody CategoryRequest request) {
        return catalogService.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    public Category updateCategory(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return catalogService.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public void deleteCategory(@PathVariable UUID id) {
        catalogService.deactivateCategory(id);
    }

    @PostMapping("/products")
    public Product createProduct(@Valid @RequestBody ProductRequest request) {
        return catalogService.createProduct(request);
    }

    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        return catalogService.updateProduct(id, request);
    }

    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable UUID id) {
        catalogService.deactivateProduct(id);
    }
}
