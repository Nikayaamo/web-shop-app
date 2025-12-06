package com.example.Furniture.controller;

import com.example.Furniture.entity.Favorite;
import com.example.Furniture.entity.Review;
import com.example.Furniture.repository.FavoriteRepository;
import com.example.Furniture.repository.ReviewRepository;
import com.example.Furniture.repository.FurnitureItemRepository;
import com.example.Furniture.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteRepository favoriteRepository;
    private final FurnitureItemRepository furnitureRepository;
    private final UserService userService;

    @GetMapping("/favorites")
    public String myFavorites(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        userService.getUserByUsername(principal.getName()).ifPresent(user -> {
            model.addAttribute("favorites", favoriteRepository.findByUser(user));
        });
        return "favorites";
    }

    @PostMapping("/favorites/add/{furnitureId}")
    public String addFavorite(@PathVariable Long furnitureId, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            redirectAttributes.addFlashAttribute("error", "Sign in first");
            return "redirect:/login";
        }
        userService.getUserByUsername(principal.getName()).ifPresent(user -> {
            furnitureRepository.findById(furnitureId).ifPresent(furniture -> {
                if (!favoriteRepository.existsByUserAndFurniture(user, furniture)) {
                    Favorite fav = new Favorite();
                    fav.setUser(user);
                    fav.setFurniture(furniture);
                    favoriteRepository.save(fav);
                }
            });
        });
        redirectAttributes.addFlashAttribute("success", "Added to favorites");
        return "redirect:/furniture/" + furnitureId;
    }

    @PostMapping("/favorites/remove/{furnitureId}")
    public String removeFavorite(@PathVariable Long furnitureId, Principal principal) {
        if (principal == null) return "redirect:/login";
        userService.getUserByUsername(principal.getName()).ifPresent(user -> {
            furnitureRepository.findById(furnitureId).ifPresent(furniture -> {
                favoriteRepository.findByUserAndFurniture(user, furniture).ifPresent(favoriteRepository::delete);
            });
        });
        return "redirect:/favorites";
    }
}
