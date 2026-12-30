package com.gametop.service;

import com.gametop.dao.OrderDao;
import com.gametop.dao.PaymentDao;
import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.InvalidOrderStateException;
import com.gametop.exception.PaymentFailedException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Order;
import com.gametop.model.Payment;
import com.gametop.model.PaymentType;
import com.gametop.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Pembayaran pesanan (KF-13) dengan verifikasi manual oleh Admin:
 * 1) createPayment() -> pembeli memilih metode, sistem membuat nomor VA / QRIS / tagihan e-wallet / kode bayar;
 * 2) submitProof()   -> pembeli membayar lalu mengunggah bukti, pembayaran "Menunggu Verifikasi";
 * 3) approve()       -> Admin mengecek bukti dan menerima, pesanan menjadi Dibayar;
 *    reject()        -> Admin menolak dengan alasan, pembeli bisa mengunggah ulang atau ganti metode.
 */
@Service
public class PaymentService {

    private final OrderService orderService;
    private final OrderDao orderDao;
    private final PaymentDao paymentDao;
    private final ProofStorageService proofStorage;

    public PaymentService(OrderService orderService, OrderDao orderDao, PaymentDao paymentDao, ProofStorageService proofStorage) {
        this.orderService = orderService;
        this.orderDao = orderDao;
        this.paymentDao = paymentDao;
        this.proofStorage = proofStorage;
    }

    /**
     * Membuat instruksi pembayaran. Objek dibuat oleh PaymentFactory lalu dipanggil lewat tipe abstrak
     * Payment -> generateReference() yang berjalan ditentukan saat runtime (polymorphism).
     * Satu pesanan punya satu data pembayaran: ganti metode memperbarui baris yang sama.
     */
    @Transactional
    public Payment createPayment(String orderCode, User user, PaymentType type, String channel, String phoneNumber) {
        Order order = awaitingOrder(orderCode, user);
        if (order.getPayment() != null && order.getPayment().isWaitingVerification()) {
            throw new BusinessRuleException("Bukti pembayaran sedang diperiksa Admin. Tunggu hasil verifikasinya.");
        }
        Payment payment = PaymentFactory.create(type, order, channel, phoneNumber);
        paymentDao.findByOrderId(order.getId()).ifPresent(existing -> payment.setId(existing.getId()));
        if (!payment.issue()) {
            throw new BusinessRuleException("Data pembayaran tidak valid. Muat ulang halaman lalu coba lagi.");
        }
        paymentDao.save(payment);
        order.setPayment(payment);
        return payment;
    }

    /**
     * Pembeli mengunggah bukti bayar. Pesanan tetap "Menunggu Pembayaran" sampai Admin memeriksa buktinya.
     * Jika batas waktu sudah lewat, status EXPIRED disimpan (noRollbackFor) lalu PaymentFailedException dilempar.
     */
    @Transactional(noRollbackFor = PaymentFailedException.class)
    public Payment submitProof(String orderCode, User user, MultipartFile proof) {
        Order order = awaitingOrder(orderCode, user);
        Payment payment = order.getPayment();
        if (payment == null || !(payment.isPending() || payment.isRejected())) {
            throw new BusinessRuleException("Pilih metode pembayaran terlebih dahulu.");
        }
        payment.setOrder(order);
        if (payment.isExpired()) {
            payment.markExpired();
            paymentDao.save(payment);
            throw new PaymentFailedException("Batas waktu pembayaran via " + payment.getChannelLabel()
                    + " sudah habis. Silakan pilih metode pembayaran lagi.");
        }
        String file = proofStorage.store(order.getOrderCode(), proof);
        if (!payment.submitProof(file)) {
            throw new BusinessRuleException("Bukti pembayaran tidak dapat dikirim. Muat ulang halaman lalu coba lagi.");
        }
        paymentDao.save(payment);
        return payment;
    }

    /**
     * Admin menerima pembayaran: processPayment() dipanggil lewat tipe abstrak Payment (polymorphism),
     * lalu pesanan berpindah ke status Dibayar.
     */
    @Transactional
    public Order approve(Long orderId) {
        Order order = orderService.getById(orderId);
        Payment payment = waitingPayment(order);
        if (!payment.processPayment()) {
            throw new InvalidOrderStateException("Pembayaran pesanan " + order.getOrderCode() + " tidak dapat diterima.");
        }
        paymentDao.save(payment);
        order.markAsPaid();
        orderDao.updateStatus(order);
        return order;
    }

    /** Admin menolak bukti pembayaran; pembeli melihat alasannya dan bisa mengunggah ulang. */
    @Transactional
    public Order reject(Long orderId, String reason) {
        Order order = orderService.getById(orderId);
        Payment payment = waitingPayment(order);
        String note = reason == null ? "" : reason.trim();
        if (note.length() < 5) {
            throw new ValidationException("reason", "Tulis alasan penolakan (minimal 5 karakter).");
        }
        if (note.length() > 500) note = note.substring(0, 500);
        payment.reject(note);
        paymentDao.save(payment);
        return order;
    }

    public List<Order> awaitingVerification() { return orderDao.findAwaitingVerification(); }

    public long countAwaitingVerification() { return orderDao.countAwaitingVerification(); }

    private Payment waitingPayment(Order order) {
        Payment payment = order.getPayment();
        if (!order.isAwaitingPayment() || payment == null || !payment.isWaitingVerification()) {
            throw new InvalidOrderStateException("Pesanan " + order.getOrderCode() + " tidak sedang menunggu verifikasi pembayaran.");
        }
        payment.setOrder(order);
        return payment;
    }

    private Order awaitingOrder(String orderCode, User user) {
        Order order = orderService.getForUser(orderCode, user);
        if (!order.isAwaitingPayment()) {
            throw new InvalidOrderStateException("Pesanan " + order.getOrderCode() + " tidak sedang menunggu pembayaran.");
        }
        return order;
    }
}
