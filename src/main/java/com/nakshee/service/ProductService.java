package com.nakshee.service;

import com.nakshee.model.*;
import com.nakshee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public Page<Product> getAllProducts(int page, int size, String sort) {
        return productRepository.findByActiveTrue(buildPageable(page, size, sort));
    }

    public Page<Product> getProductsByCategory(String slug, int page, int size, String sort,
                                                BigDecimal minPrice, BigDecimal maxPrice) {
        Category cat = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Category not found: " + slug));

        if (minPrice != null || maxPrice != null) {
            return productRepository.findByCategoryWithFilters(cat, minPrice, maxPrice, buildPageable(page, size, sort));
        }
        return productRepository.findByCategoryAndActiveTrue(cat, buildPageable(page, size, sort));
    }

    public Page<Product> search(String query, int page, int size) {
        return productRepository.search(query, PageRequest.of(page, size));
    }

    public Optional<Product> getBySlug(String slug) {
        return productRepository.findBySlug(slug);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> getFeatured() {
        return productRepository.findByFeaturedTrueAndActiveTrue();
    }

    public List<Product> getNewArrivals() {
        return productRepository.findByNewArrivalTrueAndActiveTrue();
    }

    public List<Product> getSaleProducts() {
        return productRepository.findByOnSaleTrueAndActiveTrue();
    }

    public List<Product> getRelated(Long productId, Category category) {
        return productRepository.findRelatedProducts(productId, category, PageRequest.of(0, 8));
    }

    private Pageable buildPageable(int page, int size, String sort) {
        Sort s;
        switch (sort == null ? "newest" : sort) {
            case "price-asc"  -> s = Sort.by("price").ascending();
            case "price-desc" -> s = Sort.by("price").descending();
            case "rating"     -> s = Sort.by("averageRating").descending();
            case "popular"    -> s = Sort.by("reviewCount").descending();
            default            -> s = Sort.by("createdAt").descending();
        }
        return PageRequest.of(page, size, s);
    }

    @Transactional
    public void updateAverageRating(Product product, List<Review> reviews) {
        if (reviews.isEmpty()) return;
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
        product.setAverageRating(avg);
        product.setReviewCount(reviews.size());
        productRepository.save(product);
    }
}
