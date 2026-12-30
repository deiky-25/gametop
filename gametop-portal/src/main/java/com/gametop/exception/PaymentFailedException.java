package com.gametop.exception;

/** Simulasi pembayaran gagal. */
public class PaymentFailedException extends GameTopException {
    public PaymentFailedException(String message) { super(message); }
    @Override public int getStatusCode() { return 402; }
    @Override public String getTitle() { return "Pembayaran gagal"; }
}
