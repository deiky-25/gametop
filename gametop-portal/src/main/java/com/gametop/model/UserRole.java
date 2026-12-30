package com.gametop.model;

/** «enumeration» UserRole */
public enum UserRole {
    CUSTOMER("Customer"),
    ADMIN("Admin");

    private final String label;

    UserRole(String label) { this.label = label; }

    public String getLabel() { return label; }
}
