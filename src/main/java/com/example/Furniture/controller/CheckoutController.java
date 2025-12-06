package com.example.Furniture.controller;

import com.example.Furniture.entity.Order;
import com.example.Furniture.model.Cart;
import com.example.Furniture.service.OrderService;
import com.example.Furniture.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class CheckoutController {
    private final Cart cart;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("/checkout")
    public String checkoutForm(Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/cart";
        }

        if (principal == null) {
            redirectAttributes.addFlashAttribute("error", "Sign in first");
            return "redirect:/register";
        }

        if (!model.containsAttribute("order")) {
            model.addAttribute("order", new Order());
        }
        model.addAttribute("cart", cart);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String submitOrder(@Valid @ModelAttribute("order") Order order,
                              BindingResult result,
                              Model model,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/cart";
        }

        if (principal == null) {
            redirectAttributes.addFlashAttribute("error", "Sign in first");
            return "redirect:/register";
        }

        if (result.hasErrors()) {
            model.addAttribute("cart", cart);
            return "checkout";
        }

        try {
            // set user by username (principal) -> link order to authenticated User
            userService.getUserByUsername(principal.getName()).ifPresent(order::setUser);

            var saved = orderService.createOrderFromCart(order, cart);
            redirectAttributes.addFlashAttribute("orderId", saved.getId());
            redirectAttributes.addFlashAttribute("deliveryDays", saved.getDeliveryDays());
            return "redirect:/order/confirmation";
        } catch (Exception e) {
            model.addAttribute("cart", cart);
            model.addAttribute("error", "Error processing order: " + e.getMessage());
            return "checkout";
        }
    }

    @GetMapping("/order/confirmation")
    public String confirmation(Model model) {
        return "order-confirmation";
    }
}
