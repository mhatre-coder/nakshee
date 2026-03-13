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
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final UserService userService;
    private final OrderService orderService;
    private final CategoryService categoryService;

    @GetMapping
    public String checkoutPage(Authentication auth, HttpSession session, Model model) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        Cart cart = cartService.getOrCreateCart(user);
        if (cart.getItems().isEmpty()) return "redirect:/cart";

        model.addAttribute("cart", cart);
        model.addAttribute("user", user);
        model.addAttribute("addresses", user.getAddresses());
        model.addAttribute("newAddress", new Address());
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "checkout/checkout";
    }

    @PostMapping("/place-order")
    public String placeOrder(@RequestParam(required = false) Long addressId,
                             @RequestParam String paymentMethod,
                             // new address fields
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String line1,
                             @RequestParam(required = false) String line2,
                             @RequestParam(required = false) String city,
                             @RequestParam(required = false) String state,
                             @RequestParam(required = false) String pincode,
                             Authentication auth,
                             RedirectAttributes ra) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        Cart cart = cartService.getOrCreateCart(user);

        Address address;
        if (addressId != null) {
            address = user.getAddresses().stream()
                    .filter(a -> a.getId().equals(addressId)).findFirst()
                    .orElseThrow(() -> new RuntimeException("Address not found"));
        } else {
            address = Address.builder()
                    .name(name).phone(phone).line1(line1).line2(line2)
                    .city(city).state(state).pincode(pincode).country("India")
                    .user(user).build();
        }

        Order.PaymentMethod pm = Order.PaymentMethod.valueOf(paymentMethod.toUpperCase());
        Order order = orderService.placeOrder(user, cart, address, pm);
        ra.addFlashAttribute("orderNumber", order.getOrderNumber());
        return "redirect:/checkout/success";
    }

    @GetMapping("/success")
    public String orderSuccess(Model model) {
        model.addAttribute("categories", categoryService.getAllTopLevel());
        return "checkout/success";
    }
}
