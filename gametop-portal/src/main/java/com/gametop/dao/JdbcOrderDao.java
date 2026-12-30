package com.gametop.dao;

import com.gametop.model.LeaderboardEntry;
import com.gametop.model.Customer;
import com.gametop.model.Game;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;
import com.gametop.model.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcOrderDao extends AbstractJdbcDao<Order> implements OrderDao {

    /** Status yang dihitung sebagai pendapatan. */
    private static final String REVENUE_STATUSES = "('PAID','PROCESSING','COMPLETED')";

    /** SELECT dengan JOIN lengkap: order + customer + produk + game + akun tujuan + pembayaran (opsional). */
    private static final String SELECT = "SELECT "
            + Mappers.cols("o", Mappers.ORDER) + ", "
            + Mappers.cols("c", Mappers.USER) + ", "
            + Mappers.cols("p", Mappers.PRODUCT) + ", "
            + Mappers.cols("g", Mappers.GAME) + ", "
            + Mappers.cols("a", Mappers.ACCOUNT) + ", "
            + Mappers.cols("pay", Mappers.PAYMENT)
            + " FROM orders o"
            + " JOIN users c ON c.id = o.customer_id"
            + " JOIN topup_products p ON p.id = o.product_id"
            + " JOIN games g ON g.id = p.game_id"
            + " JOIN game_accounts a ON a.id = o.game_account_id"
            + " LEFT JOIN payments pay ON pay.order_id = o.id";

    public JdbcOrderDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "orders"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "o.id"; }
    @Override protected String defaultOrder() { return "o.created_at DESC"; }

    @Override
    protected RowMapper<Order> rowMapper() {
        return rs -> {
            Order order = Mappers.order(rs, "o");
            Game game = Mappers.game(rs, "g");
            order.setCustomer(asCustomer(Mappers.user(rs, "c")));
            order.setProduct(Mappers.product(rs, "p", game));
            order.setGameAccount(Mappers.account(rs, "a", game));
            if (rs.getObject("pay_id") != null) {
                order.setPayment(Mappers.payment(rs, "pay", order));
            }
            return order;
        };
    }

    private static Customer asCustomer(User u) {
        if (u instanceof Customer c) return c;
        Customer c = new Customer();
        c.setId(u.getId());
        c.setFullName(u.getFullName());
        c.setEmail(u.getEmail());
        c.setPhoneNumber(u.getPhoneNumber());
        return c;
    }

    @Override
    protected Order insert(Order o) {
        long id = insertAndReturnKey("""
                INSERT INTO orders (order_code, customer_id, product_id, game_account_id, amount, contact_phone, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                o.getOrderCode(), o.getCustomer().getId(), o.getProduct().getId(), o.getGameAccount().getId(),
                o.getAmount(), o.getContactPhone(), o.getStatus(), o.getCreatedAt(), o.getUpdatedAt());
        o.setId(id);
        return o;
    }

    @Override
    protected Order update(Order o) {
        updateStatus(o);
        return o;
    }

    @Override
    public void updateStatus(Order o) {
        executeUpdate("UPDATE orders SET status = ?, updated_at = ? WHERE id = ?", o.getStatus(), o.getUpdatedAt(), o.getId());
    }

    @Override
    public Optional<Order> findByCode(String orderCode) {
        return queryOne(SELECT + " WHERE o.order_code = ?", rowMapper(), orderCode.trim().toUpperCase());
    }

    @Override
    public List<Order> findByCustomer(Long customerId) {
        return queryList(SELECT + " WHERE o.customer_id = ? ORDER BY o.created_at DESC", rowMapper(), customerId);
    }

    @Override
    public List<Order> search(String keyword, OrderStatus status) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null) {
            sql.append(" AND o.status = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(o.order_code) LIKE ? OR LOWER(c.full_name) LIKE ? OR LOWER(c.email) LIKE ?"
                    + " OR LOWER(g.name) LIKE ? OR LOWER(a.player_id) LIKE ?)");
            for (int i = 0; i < 5; i++) params.add(like(keyword));
        }
        sql.append(" ORDER BY o.created_at DESC");
        return queryList(sql.toString(), rowMapper(), params.toArray());
    }

    @Override
    public List<Order> findAwaitingVerification() {
        return queryList(SELECT + " WHERE pay.status = 'WAITING_VERIFICATION' ORDER BY pay.submitted_at ASC", rowMapper());
    }

    @Override
    public long countAwaitingVerification() {
        return queryLong("SELECT COUNT(*) FROM payments WHERE status = 'WAITING_VERIFICATION'");
    }

    @Override
    public List<Order> findRecent(int limit) {
        return queryList(SELECT + " ORDER BY o.created_at DESC LIMIT ?", rowMapper(), limit);
    }

    @Override
    public Map<OrderStatus, Long> countByStatus() {
        Map<OrderStatus, Long> result = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) result.put(s, 0L);
        queryList("SELECT status, COUNT(*) FROM orders GROUP BY status", rs -> {
            result.put(OrderStatus.valueOf(rs.getString(1)), rs.getLong(2));
            return null;
        });
        return result;
    }

    @Override
    public BigDecimal totalRevenue() {
        return queryOne("SELECT COALESCE(SUM(amount), 0) FROM orders WHERE status IN " + REVENUE_STATUSES,
                rs -> rs.getBigDecimal(1)).orElse(BigDecimal.ZERO);
    }

    /** Pendapatan per hari, hari tanpa transaksi tetap muncul dengan nilai 0 (LinkedHashMap terurut). */
    @Override
    public Map<LocalDate, BigDecimal> dailyRevenue(int days) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        Map<LocalDate, BigDecimal> series = new LinkedHashMap<>();
        for (int i = 0; i < days; i++) series.put(start.plusDays(i), BigDecimal.ZERO);
        queryList("SELECT DATE(created_at), SUM(amount) FROM orders WHERE status IN " + REVENUE_STATUSES
                + " AND created_at >= ? GROUP BY DATE(created_at)", rs -> {
            LocalDate day = rs.getDate(1).toLocalDate();
            BigDecimal total = rs.getBigDecimal(2);
            series.computeIfPresent(day, (d, old) -> total);
            return null;
        }, start.atStartOfDay());
        return series;
    }

    @Override
    public Map<String, Long> topGames(int limit) {
        Map<String, Long> result = new LinkedHashMap<>();
        queryList("""
                SELECT g.name, COUNT(o.id) total FROM orders o
                JOIN topup_products p ON p.id = o.product_id JOIN games g ON g.id = p.game_id
                WHERE o.status <> 'CANCELLED' GROUP BY g.id, g.name ORDER BY total DESC LIMIT ?""", rs -> {
            result.put(rs.getString(1), rs.getLong(2));
            return null;
        }, limit);
        return result;
    }

    @Override
    public List<LeaderboardEntry> topSpenders(int limit, int days) {
        String filter = days > 0 ? " AND o.created_at >= ?" : "";
        List<Object> params = new ArrayList<>();
        if (days > 0) params.add(LocalDate.now().minusDays(days - 1L).atStartOfDay());
        params.add(limit);
        int[] rank = {0};
        return queryList("SELECT c.full_name, COUNT(o.id), SUM(o.amount) total FROM orders o JOIN users c ON c.id = o.customer_id"
                + " WHERE o.status IN " + REVENUE_STATUSES + filter
                + " GROUP BY c.id, c.full_name ORDER BY total DESC LIMIT ?",
                rs -> new LeaderboardEntry(++rank[0], rs.getString(1), rs.getLong(2), rs.getBigDecimal(3)),
                params.toArray());
    }
}
