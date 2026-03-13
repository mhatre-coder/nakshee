package com.nakshee.controller;

import com.nakshee.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featured", productService.getFeatured());
        model.addAttribute("newArrivals", productService.getNewArrivals());
        model.addAttribute("saleProducts", productService.getSaleProducts());
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "home";
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", defaultValue = "") String query,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "24") int size,
                         Model model) {
        model.addAttribute("products", productService.search(query, page, size));
        model.addAttribute("query", query);
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "search";
    }

    @GetMapping("/pages/about-us")
    public String aboutUs(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "pages/about";
    }

    @GetMapping("/pages/contact-us")
    public String contactUs(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "pages/contact";
    }

    @GetMapping("/pages/faq")
    public String faq(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "pages/faq";
    }

    @GetMapping("/pages/shipping-policy")
    public String shippingPolicy(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "pages/shipping";
    }

    @GetMapping("/pages/return-policy")
    public String returnPolicy(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "pages/return-policy";
    }
}
