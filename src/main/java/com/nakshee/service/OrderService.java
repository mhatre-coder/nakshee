package com.nakshee.service;

import com.nakshee.model.*;
import com.nakshee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;

    public Order placeOrder(User user, Cart cart, Address address, Order.PaymentMethod paymentMethod) {
        if (cart.getItems().isEmpty()) throw new RuntimeException("Cart is empty");

        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal delivery = subtotal.compareTo(new BigDecimal("999")) >= 0
                ? BigDecimal.ZERO : new BigDecimal("49");
        BigDecimal discount = cart.getTotalDiscount();

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .totalAmount(cart.getMrpTotal())
                .discountAmount(discount)
                .deliveryCharge(delivery)
                .finalAmount(subtotal.add(delivery))
                .shippingName(address.getName())
                .shippingPhone(address.getPhone())
                .shippingAddress(address.getLine1() + (address.getLine2() != null ? ", " + address.getLine2() : ""))
                .shippingCity(address.getCity())
                .shippingState(address.getState())
                .shippingPincode(address.getPincode())
                .paymentMethod(paymentMethod)
                .status(Order.OrderStatus.PLACED)
                .build();

        List<OrderItem> items = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(ci.getProduct())
                    .quantity(ci.getQuantity())
                    .size(ci.getSize())
                    .price(ci.getProduct().getPrice())
                    .mrp(ci.getProduct().getMrp() != null ? ci.getProduct().getMrp() : ci.getProduct().getPrice())
                    .build();
            items.add(oi);
        }
        order.setItems(items);
        Order saved = orderRepository.save(order);
        cartService.clearCart(cart);
        return saved;
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Order> getByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    public Order updateStatus(Long orderId, Order.OrderStatus status) {
        Order order = getById(orderId);
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    private String generateOrderNumber() {
        String prefix = "NK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String suffix = String.format("%05d", (int)(Math.random() * 99999));
        return prefix + suffix;
    }
}
