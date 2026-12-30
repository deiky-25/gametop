package com.gametop.model;

import com.gametop.exception.InvalidOrderStateException;
import com.gametop.exception.ValidationException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/** SupportTicket — pertanyaan/keluhan pengguna lewat fitur Bantuan, dijawab oleh Admin. */
public class SupportTicket implements Identifiable<Long> {

    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyMMdd");

    private Long id;
    private String ticketCode;
    private User user;
    private String orderCode;
    private TicketTopic topic;
    private String message;
    private TicketStatus status;
    private String adminReply;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SupportTicket() { }

    public SupportTicket(User user, TicketTopic topic, String orderCode, String message) {
        ValidationException errors = new ValidationException();
        if (topic == null) errors.addError("topic", "Pilih topik pertanyaan.");
        if (message == null || message.trim().length() < 10) errors.addError("message", "Ceritakan masalahnya minimal 10 karakter.");
        else if (message.length() > 2000) errors.addError("message", "Pesan maksimal 2000 karakter.");
        errors.throwIfAny();
        this.user = user;
        this.topic = topic;
        this.orderCode = (orderCode == null || orderCode.isBlank()) ? null : orderCode.trim().toUpperCase();
        this.message = message.trim();
        this.status = TicketStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = createdAt;
        this.ticketCode = "TK" + createdAt.format(CODE_DATE) + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    /** Admin membalas tiket. */
    public void reply(String text) {
        if (status == TicketStatus.CLOSED) throw new InvalidOrderStateException("Tiket yang sudah selesai tidak bisa dibalas.");
        if (text == null || text.isBlank()) throw new ValidationException("reply", "Balasan tidak boleh kosong.");
        this.adminReply = text.trim();
        this.status = TicketStatus.ANSWERED;
        this.updatedAt = LocalDateTime.now();
    }

    public void close() {
        this.status = TicketStatus.CLOSED;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOwnedBy(User u) {
        return u != null && user != null && user.getId().equals(u.getId());
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public TicketTopic getTopic() { return topic; }
    public void setTopic(TicketTopic topic) { this.topic = topic; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public String getAdminReply() { return adminReply; }
    public void setAdminReply(String adminReply) { this.adminReply = adminReply; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
