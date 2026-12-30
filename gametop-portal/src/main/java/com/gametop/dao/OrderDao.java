package com.gametop.dao;

import com.gametop.model.LeaderboardEntry;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderDao extends CrudDao<Order, Long> {
    Optional<Order> findByCode(String orderCode);
    List<Order> findByCustomer(Long customerId);
    List<Order> search(String keyword, OrderStatus status);
    List<Order> findRecent(int limit);
    /** Pesanan yang bukti pembayarannya menunggu diperiksa Admin (paling lama di atas). */
    List<Order> findAwaitingVerification();
    long countAwaitingVerification();
    void updateStatus(Order order);
    Map<OrderStatus, Long> countByStatus();
    BigDecimal totalRevenue();
    Map<LocalDate, BigDecimal> dailyRevenue(int days);
    Map<String, Long> topGames(int limit);
    List<LeaderboardEntry> topSpenders(int limit, int days);
}
