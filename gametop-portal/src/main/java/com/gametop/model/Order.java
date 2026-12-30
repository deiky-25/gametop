package com.gametop.model;

import com.gametop.exception.InvalidOrderStateException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/** Order — pesanan top-up milik seorang Customer. */
public class Order implements Identifiable<Long> {

    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyMMdd");
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private Long id;
    private String orderCode;
    private Customer customer;
    private TopUpProduct product;
    private GameAccount gameAccount;
    private BigDecimal amount;
    /** Nomor WhatsApp/HP pembeli untuk info status pesanan. */
    private String contactPhone;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Relasi 0..1 "memiliki pembayaran". */
    private Payment payment;

    public Order() { }

    /** Membuat pesanan baru: status awal PENDING_PAYMENT, harga dikunci saat pesanan dibuat. */
    public Order(Customer customer, TopUpProduct product, GameAccount gameAccount) {
        this.customer = customer;
        this.product = product;
        this.gameAccount = gameAccount;
        this.orderCode = generateCode();
        this.amount = calculateTotal();
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public static String generateCode() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder("GT").append(LocalDateTime.now().format(CODE_DATE));
        for (int i = 0; i < 6; i++) sb.append(CODE_CHARS.charAt(rnd.nextInt(CODE_CHARS.length())));
        return sb.toString();
    }

    /** Total = harga produk saat ini (satu pesanan hanya berisi satu produk). */
    public BigDecimal calculateTotal() {
        if (product == null || product.getPrice() == null) return BigDecimal.ZERO;
        return product.getPrice();
    }

    public void markAsPaid() { transitionTo(OrderStatus.PAID); }
    public void markAsProcessing() { transitionTo(OrderStatus.PROCESSING); }
    public void complete() { transitionTo(OrderStatus.COMPLETED); }

    public void cancel() {
        if (!canBeCancelled()) {
            throw new InvalidOrderStateException("Pesanan berstatus " + status.getLabel() + " tidak dapat dibatalkan.");
        }
        transitionTo(OrderStatus.CANCELLED);
    }

    public boolean canBeCancelled() {
        return status == OrderStatus.PENDING_PAYMENT || status == OrderStatus.PAID;
    }

    /** Customer hanya boleh membatalkan saat belum membayar. */
    /** Customer boleh membatalkan selama belum membayar (bukti yang sedang diperiksa Admin mengunci pesanan). */
    public boolean canBeCancelledByCustomer() {
        return status == OrderStatus.PENDING_PAYMENT && (payment == null || !payment.isWaitingVerification());
    }

    public boolean isAwaitingPayment() { return status == OrderStatus.PENDING_PAYMENT; }

    public boolean isOwnedBy(User user) {
        return user != null && customer != null && customer.getId().equals(user.getId());
    }

    /** Satu pintu perubahan status — melempar exception jika transisi tidak sah. */
    public void transitionTo(OrderStatus target) {
        if (status == target) return;
        if (!status.canTransitionTo(target)) {
            throw new InvalidOrderStateException(
                    "Status tidak dapat diubah dari " + status.getLabel() + " ke " + target.getLabel() + ".");
        }
        this.status = target;
        this.updatedAt = LocalDateTime.now();
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public TopUpProduct getProduct() { return product; }
    public void setProduct(TopUpProduct product) { this.product = product; }
    public GameAccount getGameAccount() { return gameAccount; }
    public void setGameAccount(GameAccount gameAccount) { this.gameAccount = gameAccount; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
}
