package com.example.Furniture.controller;

import com.example.Furniture.model.Cart;
import com.example.Furniture.service.FurnitureItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {
    private final Cart cart;
    private final FurnitureItemService furnitureItemService;

    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            furnitureItemService.getFurnitureItemById(id).ifPresent(cart::addItem);
            redirectAttributes.addAttribute("added", "true");
            return "redirect:/furniture/{id}";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding item to cart: " + e.getMessage());
            return "redirect:/furniture";
        }
    }

    @GetMapping
    public String viewCart(Model model) {
        try {
            model.addAttribute("cart", cart);
            return "cart";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading cart: " + e.getMessage());
            return "cart";
        }
    }

    @PostMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cart.removeItem(id);
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error removing item from cart: " + e.getMessage());
            return "redirect:/cart";
        }
    }
}
