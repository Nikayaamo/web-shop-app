package com.example.Furniture.repository;

import com.example.Furniture.entity.FurnitureItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FurnitureItemRepository extends JpaRepository<FurnitureItem, Long> {
    List<FurnitureItem> findByCategoryId(Long categoryId);
    List<FurnitureItem> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT f FROM FurnitureItem f WHERE f.price BETWEEN :minPrice AND :maxPrice")
    List<FurnitureItem> findByPriceRange(@Param("minPrice") java.math.BigDecimal minPrice, 
                                         @Param("maxPrice") java.math.BigDecimal maxPrice);
    
    List<FurnitureItem> findByStockQuantityGreaterThan(Integer quantity);
    
    // Optimized queries with eager loading to prevent N+1 problem
    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category WHERE f.category.id = :categoryId")
    List<FurnitureItem> findByCategoryIdWithEagerLoad(@Param("categoryId") Long categoryId);
    
    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<FurnitureItem> findByNameContainingIgnoreCaseWithEagerLoad(@Param("searchTerm") String searchTerm);

    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<FurnitureItem> findByNameOrDescriptionContainingIgnoreCaseWithEagerLoad(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category")
    List<FurnitureItem> findAllWithEagerLoad();
    
    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category WHERE f.stockQuantity > :quantity")
    List<FurnitureItem> findByStockQuantityGreaterThanWithEagerLoad(@Param("quantity") Integer quantity);
    
    // Eagerly load a single item by ID with category
    @Query("SELECT DISTINCT f FROM FurnitureItem f JOIN FETCH f.category WHERE f.id = :id")
    Optional<FurnitureItem> findByIdWithEagerLoad(@Param("id") Long id);
}

