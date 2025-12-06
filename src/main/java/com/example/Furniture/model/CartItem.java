package com.example.Furniture.model;

import com.example.Furniture.entity.FurnitureItem;

public class CartItem {
    private FurnitureItem item;
    private int quantity;

    public CartItem(FurnitureItem item) {
        this.item = item;
        this.quantity = 1;
    }

    public FurnitureItem getItem() {
        return item;
    }

    public void setItem(FurnitureItem item) {
        this.item = item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void increment() {
        this.quantity++;
    }

    public void decrement() {
        if (this.quantity > 0) this.quantity--;
    }
}
