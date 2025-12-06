package com.example.Furniture.controller;

import com.example.Furniture.entity.Category;
import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.service.CategoryService;
import com.example.Furniture.service.FurnitureItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/")
public class FurnitureController {
    private final FurnitureItemService furnitureItemService;
    private final CategoryService categoryService;

    @GetMapping
    public String home(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("featuredItems", furnitureItemService.getAvailableFurnitureItems()
                .stream()
                .limit(6)
                .toList());
        return "index";
    }

    @GetMapping("/furniture")
    public String listFurniture(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String material,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        List<FurnitureItem> items;
        
        // Apply filters in priority order
        if (categoryId != null) {
            items = furnitureItemService.getFurnitureItemsByCategory(categoryId);
        } else if (search != null && !search.isEmpty()) {
            items = furnitureItemService.searchFurnitureItems(search);
        } else if (minPrice != null || maxPrice != null) {
            BigDecimal min = minPrice != null ? minPrice : BigDecimal.ZERO;
            BigDecimal max = maxPrice != null ? maxPrice : new BigDecimal("999999");
            items = furnitureItemService.getFurnitureItemsByPriceRange(min, max);
        } else {
            items = furnitureItemService.getAllFurnitureItems();
        }
        
        // Apply material filter
        if (material != null && !material.isEmpty()) {
            items = items.stream()
                    .filter(item -> item.getMaterial() != null && item.getMaterial().equalsIgnoreCase(material))
                    .toList();
        }
        
        // Safe pagination: compute total pages, clamp requested page, then subList
        int totalPages = items.isEmpty() ? 0 : (items.size() + size - 1) / size;
        int safePage = page;
        if (totalPages == 0) {
            safePage = 0;
        } else if (page < 0) {
            safePage = 0;
        } else if (page >= totalPages) {
            safePage = totalPages - 1;
        }
        int start = safePage * size;
        int end = Math.min(start + size, items.size());
        List<FurnitureItem> paginatedItems = (items.isEmpty() || start >= items.size()) ? List.of() : items.subList(start, end);
        
        model.addAttribute("items", paginatedItems);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("searchTerm", search);
        model.addAttribute("currentPage", safePage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("selectedMaterial", material);
        return "furniture/list";
    }

    @GetMapping("/furniture/{id}")
    public String viewFurnitureItem(@PathVariable Long id, Model model) {
        Optional<FurnitureItem> item = furnitureItemService.getFurnitureItemById(id);
        if (item.isPresent()) {
            model.addAttribute("item", item.get());
            return "furniture/view";
        }
        return "redirect:/furniture";
    }

    @GetMapping("/furniture/new")
    public String showCreateForm(Model model) {
        model.addAttribute("furnitureItem", new FurnitureItem());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "furniture/form";
    }

    @PostMapping("/furniture/new")
    public String createFurnitureItem(
            @Valid @ModelAttribute FurnitureItem furnitureItem,
            BindingResult result,
            @RequestParam(required = false) Long categoryId,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "furniture/form";
        }
        // Determine selected category id: prefer explicit categoryId param, otherwise check nested binding
        Long selectedCategoryId = categoryId;
        if (selectedCategoryId == null && furnitureItem.getCategory() != null) {
            selectedCategoryId = furnitureItem.getCategory().getId();
        }

        if (selectedCategoryId == null) {
            result.rejectValue("category", "NotNull", "Category is required");
            model.addAttribute("categories", categoryService.getAllCategories());
            return "furniture/form";
        }

        try {
            categoryService.getCategoryById(selectedCategoryId).ifPresent(furnitureItem::setCategory);
            furnitureItemService.saveFurnitureItem(furnitureItem);
            redirectAttributes.addFlashAttribute("successMessage", "Furniture item created successfully!");
            return "redirect:/furniture";
        } catch (Exception e) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("error", "Error creating furniture item: " + e.getMessage());
            return "furniture/form";
        }
    }

    @GetMapping("/furniture/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<FurnitureItem> item = furnitureItemService.getFurnitureItemById(id);
        if (item.isPresent()) {
            model.addAttribute("furnitureItem", item.get());
            model.addAttribute("categories", categoryService.getAllCategories());
            return "furniture/form";
        }
        return "redirect:/furniture";
    }

    @PostMapping("/furniture/{id}/edit")
    public String updateFurnitureItem(
            @PathVariable Long id,
            @Valid @ModelAttribute FurnitureItem furnitureItem,
            BindingResult result,
            @RequestParam(required = false) Long categoryId,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "furniture/form";
        }
        // Determine selected category id: prefer explicit categoryId param, otherwise check nested binding
        Long selectedCategoryId = categoryId;
        if (selectedCategoryId == null && furnitureItem.getCategory() != null) {
            selectedCategoryId = furnitureItem.getCategory().getId();
        }

        if (selectedCategoryId == null) {
            result.rejectValue("category", "NotNull", "Category is required");
            model.addAttribute("categories", categoryService.getAllCategories());
            return "furniture/form";
        }

        try {
            furnitureItem.setId(id);
            categoryService.getCategoryById(selectedCategoryId).ifPresent(furnitureItem::setCategory);
            furnitureItemService.saveFurnitureItem(furnitureItem);
            redirectAttributes.addFlashAttribute("successMessage", "Furniture item updated successfully!");
            return "redirect:/furniture";
        } catch (Exception e) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("error", "Error updating furniture item: " + e.getMessage());
            return "furniture/form";
        }
    }

    @PostMapping("/furniture/{id}/delete")
    public String deleteFurnitureItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            furnitureItemService.deleteFurnitureItem(id);
            redirectAttributes.addFlashAttribute("successMessage", "Furniture item deleted successfully!");
            return "redirect:/furniture";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting furniture item: " + e.getMessage());
            return "redirect:/furniture";
        }
    }

    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "categories/list";
    }

    @GetMapping("/categories/new")
    public String showCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping("/categories/new")
    public String createCategory(
            @Valid @ModelAttribute Category category,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        
        try {
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", "Category created successfully!");
            return "redirect:/categories";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating category: " + e.getMessage());
            return "redirect:/categories";
        }
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully!");
            return "redirect:/categories";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting category: " + e.getMessage());
            return "redirect:/categories";
        }
    }
}

