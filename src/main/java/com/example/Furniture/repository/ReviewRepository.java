package com.example.Furniture.repository;

import com.example.Furniture.entity.Review;
import com.example.Furniture.entity.FurnitureItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByFurniture(FurnitureItem furniture);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.furniture = ?1")
    Double getAverageRating(FurnitureItem furniture);
}
