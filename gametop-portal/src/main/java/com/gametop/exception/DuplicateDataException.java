package com.gametop.exception;

/** Data unik sudah dipakai (mis. email terdaftar). */
public class DuplicateDataException extends BusinessRuleException {
    public DuplicateDataException(String message) { super(message); }
    @Override public String getTitle() { return "Data sudah ada"; }
}
