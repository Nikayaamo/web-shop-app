package com.example.Furniture.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "furniture_items", indexes = {
    @Index(name = "idx_category_id", columnList = "category_id"),
    @Index(name = "idx_name", columnList = "name"),
    @Index(name = "idx_price", columnList = "price"),
    @Index(name = "idx_material", columnList = "material"),
    @Index(name = "idx_stock_quantity", columnList = "stock_quantity")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FurnitureItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotBlank(message = "Material is required")
    @Column(nullable = false)
    private String material;

    @NotBlank(message = "Color is required")
    @Column(nullable = false)
    private String color;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Column(nullable = false)
    private Integer stockQuantity;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;

    // Additional images for gallery
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl2;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl3;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl4;

    // Characteristics
    @Size(max = 50, message = "Width must not exceed 50 characters")
    private String width;  // e.g., "120 cm"

    @Size(max = 50, message = "Depth must not exceed 50 characters")
    private String depth;  // e.g., "80 cm"

    @Size(max = 50, message = "Height must not exceed 50 characters")
    private String height;  // e.g., "90 cm"

    @Size(max = 50, message = "Weight must not exceed 50 characters")
    private String weight;  // e.g., "45 kg"

    @Size(max = 100, message = "Upholstery must not exceed 100 characters")
    private String upholstery;  // For soft furniture

    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;  // Country of origin

    @Size(max = 100, message = "Warranty must not exceed 100 characters")
    private String warranty;  // e.g., "2 years"

    @Size(max = 50, message = "Max load must not exceed 50 characters")
    private String maxLoad;  // e.g., "150 kg"

    // Badge flags
    private Boolean bestseller = false;
    private Boolean isNew = false;
    private Boolean inStock = true;

    @Min(value = 0, message = "Discount cannot be negative")
    @Max(value = 100, message = "Discount cannot exceed 100")
    private Integer discountPercent = 0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    @NotNull(message = "Category is required")
    private Category category;
}

