package com.gametop.model;

/** «enumeration» Topik pertanyaan pada fitur Bantuan. */
public enum TicketTopic {
    PAYMENT("Pembayaran"),
    ORDER("Top up belum masuk"),
    ACCOUNT("Akun & login"),
    OTHER("Lainnya");

    private final String label;

    TicketTopic(String label) { this.label = label; }

    public String getLabel() { return label; }
}
