package com.example.Furniture.controller;

import com.example.Furniture.entity.Order;
import com.example.Furniture.service.UserService;
import com.example.Furniture.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class OrderController {
    private final OrderRepository orderRepository;
    private final UserService userService;

    @GetMapping("/orders")
    public String myOrders(Model model, Principal principal) {
        try {
            if (principal == null) {
                return "redirect:/login";
            }
            userService.getUserByUsername(principal.getName()).ifPresent(user -> {
                model.addAttribute("orders", orderRepository.findByUser(user));
            });
            return "orders";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading orders: " + e.getMessage());
            return "orders";
        }
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model, Principal principal) {
        try {
            var opt = orderRepository.findById(id);
            if (opt.isEmpty()) return "redirect:/orders";
            Order order = opt.get();
            // ensure owner or admin
            boolean allowed = false;
            if (principal != null) {
                if (order.getUser() != null && order.getUser().getUsername().equals(principal.getName())) allowed = true;
            }
            // admin can view via /admin/** separately
            if (!allowed) return "redirect:/orders";
            model.addAttribute("order", order);
            return "order-detail";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order: " + e.getMessage());
            return "redirect:/orders";
        }
    }

    @RequestMapping("/admin/orders")
    public String adminOrders(Model model) {
        try {
            model.addAttribute("orders", orderRepository.findAll());
            return "admin-orders";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading orders: " + e.getMessage());
            return "admin-orders";
        }
    }

    @GetMapping("/admin/orders/{id}")
    public String adminOrderDetail(@PathVariable Long id, Model model) {
        try {
            var opt = orderRepository.findById(id);
            if (opt.isEmpty()) return "redirect:/admin/orders";
            model.addAttribute("order", opt.get());
            return "order-detail";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order: " + e.getMessage());
            return "redirect:/admin/orders";
        }
    }
}
