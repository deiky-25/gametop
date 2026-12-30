package com.gametop.exception;

/** Transisi status pesanan tidak sah. */
public class InvalidOrderStateException extends BusinessRuleException {
    public InvalidOrderStateException(String message) { super(message); }
    @Override public String getTitle() { return "Status pesanan tidak valid"; }
}
