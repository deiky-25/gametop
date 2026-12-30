package com.gametop.model;

import java.util.Map;

/** BankTransferPayment — pembayaran melalui virtual account bank. */
public class BankTransferPayment extends Payment {

    /** Kode perusahaan virtual account tiap bank (Java Collection: Map). */
    private static final Map<String, String> VA_PREFIX = Map.of(
            "BCA", "39001", "BNI", "8808", "BRI", "26215",
            "MANDIRI", "89508", "BSI", "9002", "PERMATA", "8625");

    private String bankName;

    public BankTransferPayment() { }

    public BankTransferPayment(Order order, String bankName) {
        super(order);
        this.bankName = bankName == null ? null : bankName.toUpperCase();
    }

    @Override
    public boolean validatePaymentData() {
        return validateCommon() && PaymentType.BANK_TRANSFER.supports(bankName);
    }

    /** Nomor VA = kode bank + 11 digit unik (total 15–16 digit). */
    @Override
    protected String generateReference() {
        return VA_PREFIX.get(bankName) + randomDigits(16 - VA_PREFIX.get(bankName).length());
    }

    /** Bank mengirim notifikasi bahwa transfer ke nomor VA sudah masuk. */
    @Override
    public boolean processPayment() {
        return confirm();
    }

    @Override public PaymentType getPaymentType() { return PaymentType.BANK_TRANSFER; }
    @Override public String getChannelName() { return bankName; }

    public String getVaNumber() { return getReferenceNumber(); }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
}
