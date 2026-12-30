package com.gametop.exception;

/** Pelanggaran aturan bisnis (mis. menghapus game yang sudah punya transaksi). */
public class BusinessRuleException extends GameTopException {
    public BusinessRuleException(String message) { super(message); }
    @Override public int getStatusCode() { return 409; }
    @Override public String getTitle() { return "Aksi tidak diizinkan"; }
}
