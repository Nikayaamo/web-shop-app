package com.example.Furniture.service;

import com.example.Furniture.entity.Order;
import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.repository.OrderRepository;
import com.example.Furniture.repository.FurnitureItemRepository;
import com.example.Furniture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatisticsService {
    
    private final OrderRepository orderRepository;
    private final FurnitureItemRepository furnitureItemRepository;
    private final UserRepository userRepository;

    /**
     * Get total revenue from all orders
     */
    public BigDecimal getTotalRevenue() {
        try {
            return orderRepository.findAll().stream()
                    .map(Order::getTotalPrice)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (Exception e) {
            log.error("Error calculating total revenue", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * Get revenue grouped by month (last 12 months)
     */
    public Map<String, BigDecimal> getMonthlyRevenue() {
        try {
            Map<String, BigDecimal> result = new LinkedHashMap<>();
            LocalDateTime now = LocalDateTime.now();
            
            for (int i = 11; i >= 0; i--) {
                YearMonth month = YearMonth.now().minusMonths(i);
                String label = month.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"));
                
                BigDecimal monthRevenue = orderRepository.findAll().stream()
                        .filter(o -> o.getCreatedAt() != null && 
                                o.getCreatedAt().getYear() == month.getYear() && 
                                o.getCreatedAt().getMonthValue() == month.getMonthValue())
                        .map(Order::getTotalPrice)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                result.put(label, monthRevenue);
            }
            return result;
        } catch (Exception e) {
            log.error("Error calculating monthly revenue", e);
            return new LinkedHashMap<>();
        }
    }

    /**
     * Get top 5 best-selling products
     */
    public List<Map<String, Object>> getTopProducts() {
        try {
            return orderRepository.findAll().stream()
                    .flatMap(o -> o.getItems().stream())
                    .collect(Collectors.groupingBy(
                            item -> item.getName(),
                            Collectors.summingInt(item -> item.getQuantity())
                    ))
                    .entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(5)
                    .map(entry -> Map.of(
                            "name", (Object) entry.getKey(),
                            "sales", (Object) entry.getValue()
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting top products", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get total number of orders
     */
    public long getTotalOrders() {
        try {
            return orderRepository.count();
        } catch (Exception e) {
            log.error("Error counting orders", e);
            return 0;
        }
    }

    /**
     * Get total number of furniture items
     */
    public long getTotalFurnitureItems() {
        try {
            return furnitureItemRepository.count();
        } catch (Exception e) {
            log.error("Error counting furniture items", e);
            return 0;
        }
    }

    /**
     * Get total number of users
     */
    public long getTotalUsers() {
        try {
            return userRepository.count();
        } catch (Exception e) {
            log.error("Error counting users", e);
            return 0;
        }
    }

    /**
     * Get user activity (orders per user)
     */
    public Map<String, Integer> getUserActivity() {
        try {
            return orderRepository.findAll().stream()
                    .filter(o -> o.getUser() != null)
                    .collect(Collectors.groupingBy(
                            o -> o.getUser().getUsername(),
                            Collectors.summingInt(o -> 1)
                    ))
                    .entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(10)
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (e1, e2) -> e1,
                            LinkedHashMap::new
                    ));
        } catch (Exception e) {
            log.error("Error getting user activity", e);
            return new LinkedHashMap<>();
        }
    }

    /**
     * Get average order value
     */
    public BigDecimal getAverageOrderValue() {
        try {
            List<Order> orders = orderRepository.findAll();
            if (orders.isEmpty()) return BigDecimal.ZERO;
            
            BigDecimal total = orders.stream()
                    .map(Order::getTotalPrice)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            return total.divide(new BigDecimal(orders.size()), 2, java.math.RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("Error calculating average order value", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * Get inventory status (low stock items)
     */
    public List<Map<String, Object>> getLowStockItems() {
        try {
            return furnitureItemRepository.findAll().stream()
                    .filter(item -> item.getStockQuantity() != null && item.getStockQuantity() < 10)
                    .sorted(Comparator.comparingInt(FurnitureItem::getStockQuantity))
                    .limit(10)
                    .map(item -> Map.of(
                            "name", (Object) item.getName(),
                            "stock", (Object) item.getStockQuantity()
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting low stock items", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get category sales distribution
     */
    public Map<String, Integer> getCategorySales() {
        try {
            return orderRepository.findAll().stream()
                    .flatMap(o -> o.getItems().stream())
                    .collect(Collectors.groupingBy(
                            item -> item.getName().substring(0, Math.min(15, item.getName().length())),
                            Collectors.summingInt(item -> item.getQuantity())
                    ))
                    .entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(8)
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (e1, e2) -> e1,
                            LinkedHashMap::new
                    ));
        } catch (Exception e) {
            log.error("Error getting category sales", e);
            return new LinkedHashMap<>();
        }
    }
}
