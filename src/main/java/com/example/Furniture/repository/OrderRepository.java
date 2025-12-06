package com.example.Furniture.repository;

import com.example.Furniture.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
	java.util.List<Order> findByUser(com.example.Furniture.entity.User user);
}
