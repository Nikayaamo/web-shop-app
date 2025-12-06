package com.example.Furniture.controller;

import com.example.Furniture.service.FurnitureItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class SearchController {
    private final FurnitureItemService furnitureItemService;

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q,
                        @RequestParam(required = false) Long categoryId,
                        Model model) {
        if (q != null && !q.trim().isEmpty()) {
            model.addAttribute("items", furnitureItemService.searchFurnitureItems(q));
            model.addAttribute("searchTerm", q);
        } else if (categoryId != null) {
            model.addAttribute("items", furnitureItemService.getFurnitureItemsByCategory(categoryId));
        } else {
            model.addAttribute("items", furnitureItemService.getAllFurnitureItems());
        }
        return "furniture/list";
    }
}
