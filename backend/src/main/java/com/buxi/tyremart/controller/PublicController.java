package com.buxi.tyremart.controller;

import com.buxi.tyremart.entity.Category;
import com.buxi.tyremart.entity.PaymentSetting;
import com.buxi.tyremart.entity.Product;
import com.buxi.tyremart.repository.PaymentSettingRepository;
import com.buxi.tyremart.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PublicController {
    private final CatalogService catalogService;
    private final PaymentSettingRepository paymentSettingRepository;

    public PublicController(CatalogService catalogService, PaymentSettingRepository paymentSettingRepository) {
        this.catalogService = catalogService;
        this.paymentSettingRepository = paymentSettingRepository;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return catalogService.categories();
    }

    @GetMapping("/products")
    public List<Product> products(@RequestParam(required = false) String query,
                                  @RequestParam(required = false) UUID categoryId) {
        return catalogService.products(query, categoryId);
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable UUID id) {
        return catalogService.product(id);
    }

    @GetMapping("/payment-settings")
    public PaymentSetting paymentSettings() {
        return paymentSettingRepository.findById((short) 1)
                .orElseThrow(() -> new IllegalArgumentException("Payment settings not configured"));
    }
}
