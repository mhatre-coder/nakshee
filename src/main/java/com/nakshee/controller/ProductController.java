package com.nakshee.controller;

import com.nakshee.model.*;
import com.nakshee.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;

    @GetMapping("/collections/{slug}")
    public String collection(@PathVariable String slug,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "24") int size,
                             @RequestParam(defaultValue = "newest") String sort,
                             @RequestParam(required = false) BigDecimal minPrice,
                             @RequestParam(required = false) BigDecimal maxPrice,
                             Model model) {
        Page<Product> products = productService.getProductsByCategory(slug, page, size, sort, minPrice, maxPrice);
        categoryService.findBySlug(slug).ifPresent(cat -> model.addAttribute("category", cat));
        model.addAttribute("products", products);
        model.addAttribute("slug", slug);
        model.addAttribute("sort", sort);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "products/collection";
    }

    @GetMapping("/products/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        Product product = productService.getBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviewService.getByProduct(product));
        model.addAttribute("related", productService.getRelated(product.getId(), product.getCategory()));
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "products/detail";
    }
}
