package com.gametop.model;

import com.gametop.exception.ValidationException;

import java.time.LocalDateTime;

/**
 * «abstract» User — class induk Customer dan Admin.
 * Encapsulation: seluruh atribut private, diakses lewat getter/setter dan method bisnis.
 */
public abstract class User implements Identifiable<Long> {

    private Long id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String phoneNumber;
    private UserRole role;
    private boolean active = true;
    private LocalDateTime createdAt;

    protected User(UserRole role) {
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    /** Memperbarui profil pengguna dengan validasi sederhana. */
    public void updateProfile(String name, String phone) {
        if (name == null || name.isBlank() || name.trim().length() < 3) {
            throw new ValidationException("fullName", "Nama minimal 3 karakter.");
        }
        if (phone != null && !phone.isBlank() && !phone.trim().matches("^(\\+62|0)8[0-9]{7,12}$")) {
            throw new ValidationException("phoneNumber", "Format nomor HP tidak valid (contoh: 081234567890).");
        }
        this.fullName = name.trim();
        this.phoneNumber = phone == null ? null : phone.trim();
    }

    public boolean isActive() { return active; }

    /** Halaman tujuan setelah login — diimplementasikan berbeda oleh tiap turunan (polymorphism). */
    public abstract String getDashboardPath();

    /** Peran pengguna — diimplementasikan oleh turunan. */
    public abstract UserRole getRole();

    public boolean isAdmin() { return getRole() == UserRole.ADMIN; }

    /** Inisial nama untuk avatar di UI. */
    public String getInitials() {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    /** Nama tersamar untuk ditampilkan di halaman publik, mis. "Ded***". */
    public String getMaskedName() {
        if (fullName == null || fullName.isBlank()) return "***";
        String first = fullName.trim().split("\\s+")[0];
        return first.substring(0, Math.min(3, first.length())) + "***";
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    protected UserRole getStoredRole() { return role; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
