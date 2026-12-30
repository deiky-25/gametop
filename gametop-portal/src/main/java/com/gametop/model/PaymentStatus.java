package com.gametop.model;

/** «enumeration» PaymentStatus */
public enum PaymentStatus {
    PENDING("Menunggu Pembayaran", "warning"),
    WAITING_VERIFICATION("Menunggu Verifikasi", "info"),
    REJECTED("Ditolak", "danger"),
    SUCCESS("Berhasil", "success"),
    FAILED("Gagal", "danger"),
    EXPIRED("Kedaluwarsa", "muted");

    private final String label;
    private final String tone;

    PaymentStatus(String label, String tone) {
        this.label = label;
        this.tone = tone;
    }

    public String getLabel() { return label; }
    public String getTone() { return tone; }
}
