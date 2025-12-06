package com.example.Furniture.controller;

import com.example.Furniture.service.AdminStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminStatisticsService adminStatisticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String dashboard(Model model) {
        model.addAttribute("totalRevenue", adminStatisticsService.getTotalRevenue());
        model.addAttribute("totalOrders", adminStatisticsService.getTotalOrders());
        model.addAttribute("totalUsers", adminStatisticsService.getTotalUsers());
        model.addAttribute("totalItems", adminStatisticsService.getTotalFurnitureItems());
        model.addAttribute("averageOrderValue", adminStatisticsService.getAverageOrderValue());
        model.addAttribute("topProducts", adminStatisticsService.getTopProducts());
        model.addAttribute("lowStockItems", adminStatisticsService.getLowStockItems());
        return "admin-dashboard";
    }

    @GetMapping("/api/statistics/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRevenueData() {
        Map<String, Object> data = new HashMap<>();
        data.put("labels", adminStatisticsService.getMonthlyRevenue().keySet());
        data.put("data", adminStatisticsService.getMonthlyRevenue().values());
        return ResponseEntity.ok(data);
    }

    @GetMapping("/api/statistics/products")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getProductsData() {
        var topProducts = adminStatisticsService.getTopProducts();
        Map<String, Object> data = new HashMap<>();
        data.put("labels", topProducts.stream().map(p -> p.get("name")).toList());
        data.put("data", topProducts.stream().map(p -> p.get("sales")).toList());
        return ResponseEntity.ok(data);
    }

    @GetMapping("/api/statistics/users")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserActivityData() {
        var userActivity = adminStatisticsService.getUserActivity();
        Map<String, Object> data = new HashMap<>();
        data.put("labels", userActivity.keySet());
        data.put("data", userActivity.values());
        return ResponseEntity.ok(data);
    }

    @GetMapping("/api/statistics/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCategoriesData() {
        var categorySales = adminStatisticsService.getCategorySales();
        Map<String, Object> data = new HashMap<>();
        data.put("labels", categorySales.keySet());
        data.put("data", categorySales.values());
        return ResponseEntity.ok(data);
    }
}
