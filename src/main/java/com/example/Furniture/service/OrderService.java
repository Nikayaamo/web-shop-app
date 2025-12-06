package com.example.Furniture.service;

import com.example.Furniture.entity.Order;
import com.example.Furniture.entity.OrderItem;
import com.example.Furniture.model.Cart;
import com.example.Furniture.model.CartItem;
import com.example.Furniture.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final EmailService emailService;

    @Transactional
    public Order createOrderFromCart(Order order, Cart cart) {
        // copy cart items into order items
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setProductId(ci.getItem().getId());
            oi.setName(ci.getItem().getName());
            oi.setImageUrl(ci.getItem().getImageUrl());
            oi.setPrice(ci.getItem().getPrice());
            oi.setQuantity(ci.getQuantity());
            order.addItem(oi);
        }

        BigDecimal total = cart.getTotalPrice();
        if (total == null) {
            total = BigDecimal.ZERO;
        }
        order.setTotalPrice(total);

        // compute delivery days randomly based on total
        int deliveryDays;
        if (total.compareTo(new BigDecimal("1000")) <= 0) {
            deliveryDays = ThreadLocalRandom.current().nextInt(10, 16); // 10-15 days
        } else {
            deliveryDays = ThreadLocalRandom.current().nextInt(20, 41); // 20-40 days
        }
        order.setDeliveryDays(deliveryDays);
        System.out.println("[DEBUG OrderService] total=" + total + ", deliveryDays=" + deliveryDays);

        Order saved = orderRepository.save(order);

        // try to send confirmation email (best-effort)
        try {
            emailService.sendOrderConfirmation(saved);
        } catch (Exception e) {
            System.err.println("[WARN] Failed to send confirmation email: " + e.getMessage());
        }

        // clear cart after saving
        cart.clear();

        return saved;
    }
}
