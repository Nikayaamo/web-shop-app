package com.example.Furniture.controller;

import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.repository.FurnitureItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminImageFixController {

    private final FurnitureItemRepository furnitureItemRepository;

    @GetMapping("/fix-images")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public String fixMissingImages() {
        try {
            List<FurnitureItem> items = furnitureItemRepository.findAll();
            String[] defaultImages = new String[]{"1furniture.jpg", "2furniture.webp", "3furniture.webp", "4furniture.webp", "5furniture.webp", "6furniture.JPG"};
            int idx = 0;
            int updated = 0;

            for (FurnitureItem item : items) {
                if (item.getImageUrl() == null || item.getImageUrl().trim().isEmpty()) {
                    item.setImageUrl(defaultImages[idx % defaultImages.length]);
                    idx++;
                    updated++;
                }
            }

            if (updated > 0) {
                furnitureItemRepository.saveAll(items);
                return "<h2 style='color: green;'>✓ Success!</h2>" +
                       "<p>Updated " + updated + " furniture items with default images.</p>" +
                       "<p>Images assigned in round-robin from: " + String.join(", ", defaultImages) + "</p>" +
                       "<a href='/furniture'>View Furniture List</a>";
            } else {
                return "<h2 style='color: blue;'>ℹ Info</h2>" +
                       "<p>All furniture items already have images assigned.</p>" +
                       "<a href='/furniture'>View Furniture List</a>";
            }
        } catch (Exception ex) {
            return "<h2 style='color: red;'>✗ Error</h2>" +
                   "<p>" + ex.getClass().getSimpleName() + ": " + ex.getMessage() + "</p>" +
                   "<a href='/furniture'>Go Back</a>";
        }
    }
}
