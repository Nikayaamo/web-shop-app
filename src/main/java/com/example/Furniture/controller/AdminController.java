package com.example.Furniture.controller;

import com.example.Furniture.entity.Order;
import com.example.Furniture.entity.User;
import com.example.Furniture.repository.OrderRepository;
import com.example.Furniture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @PostMapping("/users/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggleUserEnabled(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setEnabled(!u.isEnabled());
            userRepository.save(u);
        });
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public String promoteToAdmin(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setRole(User.Role.ADMIN);
            userRepository.save(u);
        });
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/demote")
    @PreAuthorize("hasRole('ADMIN')")
    public String demoteToUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setRole(User.Role.USER);
            userRepository.save(u);
        });
        return "redirect:/admin/users";
    }

    @GetMapping("/orders/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportOrdersCsv() {
        List<Order> orders = orderRepository.findAll();
        String header = "OrderId,Username,TotalPrice,CreatedAt,DeliveryDays,ItemsCount\n";
        String body = orders.stream().map(o -> {
            String username = o.getUser() != null ? o.getUser().getUsername() : "guest";
            return String.format("%d,%s,%.2f,%s,%d,%d",
                    o.getId(), escapeCsv(username), o.getTotalPrice() != null ? o.getTotalPrice() : 0,
                    o.getCreatedAt(), o.getDeliveryDays(), o.getItems() != null ? o.getItems().size() : 0);
        }).collect(Collectors.joining("\n"));

        byte[] csv = (header + body).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace("\r", " ").replace(",", " ");
    }
}
