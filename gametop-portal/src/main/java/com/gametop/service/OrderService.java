package com.gametop.service;

import com.gametop.dao.GameAccountDao;
import com.gametop.dao.OrderDao;
import com.gametop.dao.TopUpProductDao;
import com.gametop.model.LeaderboardEntry;
import com.gametop.exception.AccessDeniedException;
import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.InvalidOrderStateException;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Customer;
import com.gametop.model.EWalletPayment;
import com.gametop.model.GameAccount;
import com.gametop.model.Order;
import com.gametop.model.OrderStatus;
import com.gametop.model.TopUpProduct;
import com.gametop.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Checkout, pembuatan pesanan, riwayat & perubahan status (KF-09 s.d. KF-15, KF-25 s.d. KF-27). */
@Service
public class OrderService {

    private final OrderDao orderDao;
    private final TopUpProductDao productDao;
    private final GameAccountDao accountDao;

    public OrderService(OrderDao orderDao, TopUpProductDao productDao, GameAccountDao accountDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.accountDao = accountDao;
    }

    /**
     * Menyusun ringkasan pesanan (belum disimpan) — dipakai halaman checkout (KF-11).
     * Aturan: produk harus aktif & sesuai game akun tujuan; Player ID wajib.
     */
    public Order preview(Customer customer, Long gameId, Long productId, String playerId, String serverId, String nickname,
                         String contactPhone) {
        if (productId == null) throw new ValidationException("productId", "Pilih nominal top-up terlebih dahulu.");
        TopUpProduct product = productDao.findById(productId)
                .orElseThrow(() -> new ValidationException("productId", "Produk tidak ditemukan."));
        if (!product.isPurchasable()) {
            throw new BusinessRuleException("Produk " + product.getProductName() + " sedang tidak tersedia.");
        }
        if (gameId != null && !product.getGame().getId().equals(gameId)) {
            throw new ValidationException("productId", "Produk tidak sesuai dengan game yang dipilih.");
        }
        GameAccount account = new GameAccount(product.getGame(), playerId, serverId, nickname);
        ValidationException errors = new ValidationException();
        try {
            account.validateOrThrow();
        } catch (ValidationException e) {
            e.getFieldErrors().forEach(errors::addError);
        }
        if (!EWalletPayment.isValidPhone(contactPhone)) {
            errors.addError("contactPhone", "Masukkan nomor WhatsApp aktif, contoh 081234567890.");
        }
        errors.throwIfAny();
        Order order = new Order(customer, product, account);
        order.setContactPhone(EWalletPayment.normalizePhone(contactPhone));
        return order;
    }

    /** Menyimpan GameAccount + Order dalam SATU transaksi JDBC (commit/rollback bersama). */
    @Transactional
    public Order create(Customer customer, Long gameId, Long productId, String playerId, String serverId, String nickname,
                        String contactPhone) {
        Order order = preview(customer, gameId, productId, playerId, serverId, nickname, contactPhone);
        accountDao.save(order.getGameAccount());
        return orderDao.save(order);
    }

    public Order getByCode(String code) {
        if (code == null || code.isBlank()) throw new ValidationException("code", "Kode pesanan wajib diisi.");
        return orderDao.findByCode(code).orElseThrow(() -> new ResourceNotFoundException("Pesanan", code.trim().toUpperCase()));
    }

    /** Customer hanya boleh melihat pesanan miliknya sendiri; Admin boleh semua. */
    public Order getForUser(String code, User user) {
        Order order = getByCode(code);
        if (!user.isAdmin() && !order.isOwnedBy(user)) {
            throw new AccessDeniedException("Pesanan ini bukan milik Anda.");
        }
        return order;
    }

    public Order getById(Long id) {
        return orderDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pesanan", id));
    }

    public List<Order> history(User customer) {
        return orderDao.findByCustomer(customer.getId());
    }

    /** Statistik riwayat customer memakai Stream API. */
    public Map<String, Object> historySummary(List<Order> orders) {
        BigDecimal spent = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED && o.getStatus() != OrderStatus.PENDING_PAYMENT)
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<OrderStatus, Long> byStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, () -> new EnumMap<>(OrderStatus.class), Collectors.counting()));
        String favorite = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getProduct().getGame().getName(), Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("-");
        return Map.of("total", orders.size(), "spent", spent, "byStatus", byStatus, "favorite", favorite,
                "completed", byStatus.getOrDefault(OrderStatus.COMPLETED, 0L));
    }

    @Transactional
    public Order cancelByCustomer(String code, User user) {
        Order order = getForUser(code, user);
        if (!order.canBeCancelledByCustomer()) {
            throw new InvalidOrderStateException("Pesanan yang sudah dibayar atau sedang diverifikasi hanya dapat dibatalkan oleh Admin.");
        }
        order.cancel();
        orderDao.updateStatus(order);
        return order;
    }

    // ===== Admin =====
    public List<Order> search(String keyword, OrderStatus status) {
        return orderDao.search(keyword, status);
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus target) {
        Order order = getById(orderId);
        switch (target) {
            case PROCESSING -> order.markAsProcessing();
            case COMPLETED -> order.complete();
            case CANCELLED -> order.cancel();
            case PAID -> {
                if (order.getPayment() == null || !order.getPayment().isSuccessful()) {
                    throw new InvalidOrderStateException("Status 'Dibayar' hanya dapat diset melalui pembayaran yang berhasil.");
                }
                order.markAsPaid();
            }
            default -> throw new InvalidOrderStateException("Status " + target.getLabel() + " tidak dapat diset manual.");
        }
        orderDao.updateStatus(order);
        return order;
    }

    public List<LeaderboardEntry> leaderboard(int limit, int days) {
        return orderDao.topSpenders(limit, days);
    }
}
