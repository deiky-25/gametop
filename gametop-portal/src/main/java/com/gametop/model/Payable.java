package com.gametop.model;

/**
 * Kontrak untuk setiap metode pembayaran. Diimplementasikan oleh abstract class Payment
 * dan direalisasikan secara polimorfik oleh QrisPayment, BankTransferPayment (virtual account),
 * EWalletPayment, dan RetailPayment (minimarket).
 */
public interface Payable {
    boolean processPayment();
    boolean validatePaymentData();
}
