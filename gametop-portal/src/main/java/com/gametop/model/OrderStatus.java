package com.gametop.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** «enumeration» OrderStatus — tahapan transaksi beserta aturan transisinya. */
public enum OrderStatus {
    PENDING_PAYMENT("Menunggu Pembayaran", "warning", 1),
    PAID("Dibayar", "info", 2),
    PROCESSING("Diproses", "primary", 3),
    COMPLETED("Selesai", "success", 4),
    CANCELLED("Dibatalkan", "danger", 0);

    /** Peta transisi yang diizinkan (Java Collection: EnumMap + EnumSet). */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        TRANSITIONS.put(PENDING_PAYMENT, EnumSet.of(PAID, CANCELLED));
        TRANSITIONS.put(PAID, EnumSet.of(PROCESSING, CANCELLED));
        TRANSITIONS.put(PROCESSING, EnumSet.of(COMPLETED));
        TRANSITIONS.put(COMPLETED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
    }

    private final String label;
    private final String tone;
    private final int step;

    OrderStatus(String label, String tone, int step) {
        this.label = label;
        this.tone = tone;
        this.step = step;
    }

    public boolean canTransitionTo(OrderStatus target) {
        return TRANSITIONS.get(this).contains(target);
    }

    public Set<OrderStatus> nextStatuses() {
        return Collections.unmodifiableSet(TRANSITIONS.get(this));
    }

    public boolean isFinal() { return TRANSITIONS.get(this).isEmpty(); }

    public String getLabel() { return label; }
    public String getTone() { return tone; }
    public int getStep() { return step; }
}
