package com.nakshee.service;

import com.nakshee.model.*;
import com.nakshee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = Cart.builder().user(user).build();
            return cartRepository.save(c);
        });
    }

    public Cart getOrCreateGuestCart(String sessionId) {
        return cartRepository.findBySessionId(sessionId).orElseGet(() -> {
            Cart c = Cart.builder().sessionId(sessionId).build();
            return cartRepository.save(c);
        });
    }

    public Cart addItem(Cart cart, Long productId, int qty, String size) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId) && i.getSize().equals(size))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + qty);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart).product(product).quantity(qty).size(size).build();
            cart.getItems().add(item);
        }
        return cartRepository.save(cart);
    }

    public Cart updateItem(Cart cart, Long itemId, int qty) {
        cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .ifPresent(i -> {
                    if (qty <= 0) cart.getItems().remove(i);
                    else i.setQuantity(qty);
                });
        return cartRepository.save(cart);
    }

    public Cart removeItem(Cart cart, Long itemId) {
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return cartRepository.save(cart);
    }

    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public int getCartCount(Cart cart) {
        return cart == null ? 0 : cart.getTotalItems();
    }

    // Merge guest cart into user cart on login
    public void mergeGuestCart(String sessionId, User user) {
        cartRepository.findBySessionId(sessionId).ifPresent(guestCart -> {
            Cart userCart = getOrCreateCart(user);
            for (CartItem item : guestCart.getItems()) {
                addItem(userCart, item.getProduct().getId(), item.getQuantity(), item.getSize());
            }
            cartRepository.delete(guestCart);
        });
    }
}
