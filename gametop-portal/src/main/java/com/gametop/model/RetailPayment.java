package com.gametop.model;

import java.util.Map;

/** RetailPayment — bayar tunai di kasir minimarket memakai kode pembayaran. */
public class RetailPayment extends Payment {

    private static final Map<String, String> CODE_PREFIX = Map.of("ALFAMART", "GTA", "INDOMARET", "GTI");

    private String storeName;

    public RetailPayment() { }

    public RetailPayment(Order order, String storeName) {
        super(order);
        this.storeName = storeName == null ? null : storeName.toUpperCase();
    }

    @Override
    public boolean validatePaymentData() {
        return validateCommon() && PaymentType.RETAIL.supports(storeName);
    }

    /** Kode bayar yang disebutkan ke kasir. */
    @Override
    protected String generateReference() {
        return CODE_PREFIX.get(storeName) + randomDigits(12);
    }

    /** Kasir menerima uang tunai dan sistem minimarket mengirim konfirmasi. */
    @Override
    public boolean processPayment() {
        return confirm();
    }

    @Override public PaymentType getPaymentType() { return PaymentType.RETAIL; }
    @Override public String getChannelName() { return storeName; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
}
