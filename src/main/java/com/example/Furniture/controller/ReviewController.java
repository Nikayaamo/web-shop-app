package com.example.Furniture.controller;

import com.example.Furniture.entity.Review;
import com.example.Furniture.repository.ReviewRepository;
import com.example.Furniture.repository.FurnitureItemRepository;
import com.example.Furniture.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/furniture/{furnitureId}/reviews")
public class ReviewController {
    private final ReviewRepository reviewRepository;
    private final FurnitureItemRepository furnitureRepository;
    private final UserService userService;

    @PostMapping
    public String addReview(@PathVariable Long furnitureId, @Valid @ModelAttribute Review review,
                           Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            redirectAttributes.addFlashAttribute("error", "Sign in first");
            return "redirect:/login";
        }

        userService.getUserByUsername(principal.getName()).ifPresent(user -> {
            furnitureRepository.findById(furnitureId).ifPresent(furniture -> {
                review.setUser(user);
                review.setFurniture(furniture);
                reviewRepository.save(review);
            });
        });

        redirectAttributes.addFlashAttribute("success", "Review added");
        return "redirect:/furniture/" + furnitureId;
    }
}
