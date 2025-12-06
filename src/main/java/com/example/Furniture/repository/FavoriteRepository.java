package com.example.Furniture.repository;

import com.example.Furniture.entity.Favorite;
import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndFurniture(User user, FurnitureItem furniture);
    boolean existsByUserAndFurniture(User user, FurnitureItem furniture);
}
