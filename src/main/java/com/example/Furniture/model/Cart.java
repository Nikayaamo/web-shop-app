package com.example.Furniture.model;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@Component("cart")
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class Cart {
    // Use LinkedHashMap to preserve insertion order
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void addItem(com.example.Furniture.entity.FurnitureItem furnitureItem) {
        if (furnitureItem == null) return;
        Long id = furnitureItem.getId();
        if (items.containsKey(id)) {
            items.get(id).increment();
        } else {
            items.put(id, new CartItem(furnitureItem));
        }
    }

    public void removeItem(Long furnitureId) {
        items.remove(furnitureId);
    }

    public Collection<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(ci -> ci.getItem().getPrice().multiply(new BigDecimal(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }
}
