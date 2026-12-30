package com.gametop.model;

import java.math.BigDecimal;

/** Baris leaderboard top spender. Nama disamarkan demi privasi. */
public record LeaderboardEntry(int rank, String name, long totalOrders, BigDecimal totalSpent) {

    public String getMaskedName() {
        if (name == null || name.length() <= 2) return "***";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0];
        if (first.length() <= 3) return first + "***";
        return first.substring(0, 3) + "*".repeat(Math.min(5, first.length() - 3));
    }
}
