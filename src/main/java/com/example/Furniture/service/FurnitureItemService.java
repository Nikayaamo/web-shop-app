package com.example.Furniture.service;

import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.repository.FurnitureItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FurnitureItemService {
    private final FurnitureItemRepository furnitureItemRepository;

    @Transactional(readOnly = true)
    public List<FurnitureItem> getAllFurnitureItems() {
        return furnitureItemRepository.findAllWithEagerLoad();
    }

    @Transactional(readOnly = true)
    public Optional<FurnitureItem> getFurnitureItemById(Long id) {
        return furnitureItemRepository.findByIdWithEagerLoad(id);
    }

    public FurnitureItem saveFurnitureItem(FurnitureItem furnitureItem) {
        return furnitureItemRepository.save(furnitureItem);
    }

    public void deleteFurnitureItem(Long id) {
        furnitureItemRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<FurnitureItem> getFurnitureItemsByCategory(Long categoryId) {
        return furnitureItemRepository.findByCategoryIdWithEagerLoad(categoryId);
    }

    @Transactional(readOnly = true)
    public List<FurnitureItem> searchFurnitureItems(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) return furnitureItemRepository.findAllWithEagerLoad();
        return furnitureItemRepository.findByNameOrDescriptionContainingIgnoreCaseWithEagerLoad(searchTerm.trim());
    }

    @Transactional(readOnly = true)
    public List<FurnitureItem> getFurnitureItemsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return furnitureItemRepository.findByPriceRange(minPrice, maxPrice);
    }

    @Transactional(readOnly = true)
    public List<FurnitureItem> getAvailableFurnitureItems() {
        return furnitureItemRepository.findByStockQuantityGreaterThanWithEagerLoad(0);
    }
}

