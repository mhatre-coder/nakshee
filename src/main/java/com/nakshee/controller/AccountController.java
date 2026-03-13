package com.nakshee.controller;

import com.nakshee.model.*;
import com.nakshee.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final UserService userService;
    private final OrderService orderService;
    private final ProductService productService;
    private final ReviewService reviewService;
    private final CategoryService categoryService;

    private User getUser(Authentication auth) {
        return userService.findByEmail(auth.getName()).orElseThrow();
    }

    @GetMapping
    public String dashboard(Authentication auth, Model model) {
        User user = getUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("orders", orderService.getOrdersByUser(user));
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "account/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        model.addAttribute("user", getUser(auth));
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "account/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String phone,
                                Authentication auth, RedirectAttributes ra) {
        User user = getUser(auth);
        userService.updateProfile(user.getId(), firstName, lastName, phone);
        ra.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/account/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Authentication auth, RedirectAttributes ra) {
        User user = getUser(auth);
        try {
            userService.changePassword(user.getId(), currentPassword, newPassword);
            ra.addFlashAttribute("success", "Password changed successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/profile";
    }

    @GetMapping("/orders")
    public String orders(Authentication auth, Model model) {
        User user = getUser(auth);
        model.addAttribute("orders", orderService.getOrdersByUser(user));
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "account/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Authentication auth, Model model) {
        User user = getUser(auth);
        Order order = orderService.getById(id);
        if (!order.getUser().getId().equals(user.getId())) return "redirect:/account/orders";
        model.addAttribute("order", order);
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "account/order-detail";
    }

    @GetMapping("/wishlist")
    public String wishlist(Authentication auth, Model model) {
        User user = getUser(auth);
        model.addAttribute("wishlist", user.getWishlist());
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "account/wishlist";
    }

    @PostMapping("/wishlist/toggle")
    public String toggleWishlist(@RequestParam Long productId,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        User user = getUser(auth);
        Product product = productService.getById(productId);
        userService.toggleWishlist(user.getId(), product);
        ra.addFlashAttribute("wishlistMsg", "Wishlist updated.");
        return "redirect:/account/wishlist";
    }

    @PostMapping("/review")
    public String addReview(@RequestParam Long productId,
                            @RequestParam int rating,
                            @RequestParam String title,
                            @RequestParam String comment,
                            Authentication auth, RedirectAttributes ra) {
        User user = getUser(auth);
        Product product = productService.getById(productId);
        try {
            reviewService.addReview(user, product, rating, title, comment);
            ra.addFlashAttribute("reviewSuccess", "Review submitted!");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("reviewError", e.getMessage());
        }
        return "redirect:/products/" + product.getSlug();
    }
}
