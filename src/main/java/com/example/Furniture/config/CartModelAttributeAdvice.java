package com.example.Furniture.config;

import com.example.Furniture.model.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class CartModelAttributeAdvice {
    private final Cart cart;

    @ModelAttribute("cart")
    public Cart cart() {
        return cart;
    }
}
