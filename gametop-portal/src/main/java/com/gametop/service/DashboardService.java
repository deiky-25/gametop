package com.gametop.service;

import com.gametop.dao.GameDao;
import com.gametop.dao.OrderDao;
import com.gametop.dao.TopUpProductDao;
import com.gametop.dao.UserDao;
import com.gametop.model.DashboardStats;
import com.gametop.model.Order;
import com.gametop.model.UserRole;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ringkasan dashboard Admin (KF-16). */
@Service
public class DashboardService {

    private final GameDao gameDao;
    private final TopUpProductDao productDao;
    private final OrderDao orderDao;
    private final UserDao userDao;

    public DashboardService(GameDao gameDao, TopUpProductDao productDao, OrderDao orderDao, UserDao userDao) {
        this.gameDao = gameDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.userDao = userDao;
    }

    public DashboardStats stats() {
        return new DashboardStats(
                gameDao.count(),
                gameDao.countActive(),
                productDao.count(),
                userDao.countByRole(UserRole.CUSTOMER),
                orderDao.count(),
                orderDao.totalRevenue(),
                orderDao.countByStatus(),
                orderDao.dailyRevenue(14),
                orderDao.topGames(5),
                orderDao.findRecent(6));
    }

    /** Angka ringkas untuk halaman utama. */
    public Map<String, Long> publicStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("games", gameDao.countActive());
        stats.put("products", productDao.countActive());
        stats.put("orders", orderDao.count());
        stats.put("customers", userDao.countByRole(UserRole.CUSTOMER));
        return stats;
    }

    public List<Order> recentActivity(int limit) { return orderDao.findRecent(limit); }

    public Map<String, Long> topGames(int limit) { return orderDao.topGames(limit); }
}
