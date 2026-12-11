package com.buxi.tyremart.service;

import com.buxi.tyremart.dto.CategoryRequest;
import com.buxi.tyremart.dto.ProductRequest;
import com.buxi.tyremart.entity.Category;
import com.buxi.tyremart.entity.Product;
import com.buxi.tyremart.repository.CategoryRepository;
import com.buxi.tyremart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CatalogService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> categories() {
        return categoryRepository.findAll().stream().filter(Category::isActive).toList();
    }

    public List<Category> allCategories() {
        return categoryRepository.findAll();
    }

    public List<Product> products(String query, UUID categoryId) {
        return productRepository.search(query, categoryId);
    }

    public List<Product> allProducts() {
        return productRepository.findAll();
    }

    public Product product(UUID id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    @Transactional
    public Category createCategory(CategoryRequest request) {
        Category category = new Category();
        category.setId(UUID.randomUUID());
        category.setName(request.name());
        category.setSlug(request.slug());
        category.setDescription(request.description());
        category.setActive(request.active());
        category.setCreatedAt(OffsetDateTime.now());
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        category.setName(request.name());
        category.setSlug(request.slug());
        category.setDescription(request.description());
        category.setActive(request.active());
        return categoryRepository.save(category);
    }

    @Transactional
    public void deactivateCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        category.setActive(false);
        categoryRepository.save(category);
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Product product = new Product();
        applyProduct(product, request);
        product.setId(UUID.randomUUID());
        product.setCreatedAt(OffsetDateTime.now());
        product.setUpdatedAt(OffsetDateTime.now());
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        applyProduct(product, request);
        product.setUpdatedAt(OffsetDateTime.now());
        return productRepository.save(product);
    }

    @Transactional
    public void deactivateProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        product.setActive(false);
        product.setUpdatedAt(OffsetDateTime.now());
        productRepository.save(product);
    }

    private void applyProduct(Product product, ProductRequest request) {
        product.setCategoryId(request.categoryId());
        product.setName(request.name());
        product.setSlug(request.slug());
        product.setBrand(request.brand());
        product.setDescription(request.description());
        product.setSize(request.size());
        product.setVehicleType(request.vehicleType());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setLowStockThreshold(request.lowStockThreshold());
        product.setImageUrl(request.imageUrl());
        product.setActive(request.active());
    }
}
