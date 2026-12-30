package com.gametop.model;

/** «enumeration» Status tiket bantuan. */
public enum TicketStatus {
    OPEN("Menunggu balasan", "warning"),
    ANSWERED("Sudah dijawab", "success"),
    CLOSED("Selesai", "muted");

    private final String label;
    private final String tone;

    TicketStatus(String label, String tone) {
        this.label = label;
        this.tone = tone;
    }

    public String getLabel() { return label; }
    public String getTone() { return tone; }
}
