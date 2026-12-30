package com.gametop.model;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Ringkasan data dashboard Admin (KF-16). */
public record DashboardStats(
        long totalGames,
        long activeGames,
        long totalProducts,
        long totalCustomers,
        long totalOrders,
        BigDecimal revenue,
        Map<OrderStatus, Long> ordersByStatus,
        Map<LocalDate, BigDecimal> dailyRevenue,
        Map<String, Long> topGames,
        List<Order> recentOrders) {

    public long pendingWork() {
        return ordersByStatus.getOrDefault(OrderStatus.PAID, 0L) + ordersByStatus.getOrDefault(OrderStatus.PROCESSING, 0L);
    }
}
