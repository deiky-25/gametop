package com.gametop.exception;

/** Pengguna tidak memiliki hak akses ke resource. */
public class AccessDeniedException extends GameTopException {
    public AccessDeniedException(String message) { super(message); }
    @Override public int getStatusCode() { return 403; }
    @Override public String getTitle() { return "Akses ditolak"; }
}
