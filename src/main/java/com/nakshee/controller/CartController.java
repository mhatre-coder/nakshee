package com.nakshee.controller;

import com.nakshee.model.*;
import com.nakshee.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;
    private final CategoryService categoryService;

    private Cart resolveCart(Authentication auth, HttpSession session) {
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            User user = userService.findByEmail(auth.getName()).orElseThrow();
            return cartService.getOrCreateCart(user);
        }
        String sid = getOrCreateSessionId(session);
        return cartService.getOrCreateGuestCart(sid);
    }

    private String getOrCreateSessionId(HttpSession session) {
        String sid = (String) session.getAttribute("GUEST_CART_ID");
        if (sid == null) { sid = session.getId(); session.setAttribute("GUEST_CART_ID", sid); }
        return sid;
    }

    @GetMapping
    public String viewCart(Authentication auth, HttpSession session, Model model) {
        Cart cart = resolveCart(auth, session);
        model.addAttribute("cart", cart);
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "cart/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(defaultValue = "M") String size,
                            Authentication auth, HttpSession session,
                            RedirectAttributes ra) {
        Cart cart = resolveCart(auth, session);
        cartService.addItem(cart, productId, quantity, size);
        ra.addFlashAttribute("cartSuccess", "Item added to cart!");
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam Long itemId,
                             @RequestParam int quantity,
                             Authentication auth, HttpSession session) {
        Cart cart = resolveCart(auth, session);
        cartService.updateItem(cart, itemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long itemId,
                                 Authentication auth, HttpSession session) {
        Cart cart = resolveCart(auth, session);
        cartService.removeItem(cart, itemId);
        return "redirect:/cart";
    }
}
