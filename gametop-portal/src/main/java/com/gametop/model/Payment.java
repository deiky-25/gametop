package com.gametop.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * «abstract» Payment — dasar seluruh metode pembayaran.
 * Alurnya seperti toko top up dengan verifikasi manual:
 * 1) issue()          -> membuat instruksi bayar (nomor VA / kode QRIS / tagihan e-wallet / kode bayar minimarket)
 *                        dengan batas waktu, status PENDING;
 * 2) submitProof()    -> pembeli mengunggah bukti bayar, status WAITING_VERIFICATION;
 * 3) processPayment() -> Admin memeriksa bukti lalu menerima pembayaran, status SUCCESS;
 *    reject()         -> Admin menolak bukti, status REJECTED (pembeli bisa mengunggah ulang atau ganti metode).
 * processPayment() & validatePaymentData() diwarisi dari interface Payable dan diimplementasikan
 * berbeda oleh setiap subclass (polymorphism).
 */
public abstract class Payment implements Identifiable<Long>, Payable {

    private Long id;
    private String paymentCode;
    private Order order;
    private BigDecimal amount;
    private PaymentStatus status = PaymentStatus.PENDING;
    private LocalDateTime paidAt;
    private LocalDateTime expiresAt;
    private String referenceNumber;
    private String proofImage;
    private LocalDateTime submittedAt;
    private String reviewNote;
    private LocalDateTime reviewedAt;

    protected Payment() { }

    protected Payment(Order order) {
        this.order = order;
        this.amount = order.getAmount();
        this.paymentCode = "PAY" + System.currentTimeMillis() % 100_000_000 + ThreadLocalRandom.current().nextInt(100, 999);
    }

    @Override public abstract boolean processPayment();
    @Override public abstract boolean validatePaymentData();

    /** Jenis pembayaran konkret (disimpan pada kolom payment_type). */
    public abstract PaymentType getPaymentType();

    /** Kode kanal (nama bank / e-wallet / minimarket). */
    public abstract String getChannelName();

    /** Nomor yang dipakai pembeli untuk membayar: nomor VA, isi QRIS, atau kode bayar. */
    protected abstract String generateReference();

    /** Membuat instruksi pembayaran beserta batas waktunya. */
    public boolean issue() {
        if (!validatePaymentData()) {
            markFailed();
            return false;
        }
        this.referenceNumber = generateReference();
        this.status = PaymentStatus.PENDING;
        this.paidAt = null;
        this.expiresAt = LocalDateTime.now().plusMinutes(getPaymentType().getValidityMinutes());
        this.proofImage = null;
        this.submittedAt = null;
        this.reviewNote = null;
        this.reviewedAt = null;
        return true;
    }

    /** Pembeli menyerahkan bukti pembayaran; hanya bisa selama instruksi masih berlaku. */
    public boolean submitProof(String proofFile) {
        if (!canSubmitProof() || proofFile == null || proofFile.isBlank() || !validatePaymentData()) return false;
        this.proofImage = proofFile;
        this.submittedAt = LocalDateTime.now();
        this.reviewNote = null;
        this.reviewedAt = null;
        this.status = PaymentStatus.WAITING_VERIFICATION;
        return true;
    }

    /** Admin menolak bukti pembayaran beserta alasannya. */
    public boolean reject(String note) {
        if (status != PaymentStatus.WAITING_VERIFICATION) return false;
        this.status = PaymentStatus.REJECTED;
        this.reviewNote = note;
        this.reviewedAt = LocalDateTime.now();
        return true;
    }

    public boolean canSubmitProof() {
        return (status == PaymentStatus.PENDING || status == PaymentStatus.REJECTED) && !isExpired();
    }

    /** Validasi umum yang dipakai bersama oleh seluruh turunan. */
    protected boolean validateCommon() {
        return order != null
                && order.isAwaitingPayment()
                && amount != null
                && amount.signum() > 0
                && amount.compareTo(order.getAmount()) == 0;
    }

    /** Konfirmasi bersama: hanya pembayaran yang buktinya sedang diverifikasi yang bisa diterima Admin. */
    protected boolean confirm() {
        if (status != PaymentStatus.WAITING_VERIFICATION || !validatePaymentData()) return false;
        markSuccess();
        this.reviewedAt = paidAt;
        return true;
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isPending() { return status == PaymentStatus.PENDING; }

    /** Instruksi masih bisa dipakai untuk membayar / mengunggah bukti. */
    public boolean isActive() { return canSubmitProof(); }

    public boolean isWaitingVerification() { return status == PaymentStatus.WAITING_VERIFICATION; }

    public boolean isRejected() { return status == PaymentStatus.REJECTED; }

    public void markSuccess() {
        this.status = PaymentStatus.SUCCESS;
        this.paidAt = LocalDateTime.now();
    }

    public void markFailed() {
        this.status = PaymentStatus.FAILED;
        this.paidAt = null;
    }

    public void markExpired() {
        this.status = PaymentStatus.EXPIRED;
        this.paidAt = null;
    }

    public boolean isSuccessful() { return status == PaymentStatus.SUCCESS; }

    public String getChannelLabel() { return PaymentType.channelLabel(getChannelName()); }
    public String getChannelLogo() { return PaymentType.channelLogo(getChannelName()); }

    protected static String randomDigits(int length) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) sb.append(rnd.nextInt(10));
        return sb.toString();
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getPaymentCode() { return paymentCode; }
    public void setPaymentCode(String paymentCode) { this.paymentCode = paymentCode; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public String getReferenceNumber() { return referenceNumber; }
    public String getProofImage() { return proofImage; }
    public void setProofImage(String proofImage) { this.proofImage = proofImage; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public String getReviewNote() { return reviewNote; }
    public void setReviewNote(String reviewNote) { this.reviewNote = reviewNote; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
}
