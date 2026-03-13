package com.nakshee.controller;

import com.nakshee.model.Cart;
import com.nakshee.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final CartService cartService;
    private final UserService userService;
    private final CategoryService categoryService;

    @ModelAttribute("cartCount")
    public int cartCount(Authentication auth, HttpSession session) {
        try {
            Cart cart;
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                var user = userService.findByEmail(auth.getName()).orElse(null);
                if (user == null) return 0;
                cart = cartService.getOrCreateCart(user);
            } else {
                String sid = (String) session.getAttribute("GUEST_CART_ID");
                if (sid == null) return 0;
                cart = cartService.getOrCreateGuestCart(sid);
            }
            return cartService.getCartCount(cart);
        } catch (Exception e) {
            return 0;
        }
    }

    @ModelAttribute("navCategories")
    public java.util.List<com.nakshee.model.Category> navCategories() {
        return categoryService.getAllTopLevel();
    }
}
