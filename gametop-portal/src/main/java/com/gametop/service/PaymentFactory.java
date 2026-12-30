package com.gametop.service;

import com.gametop.exception.ValidationException;
import com.gametop.model.BankTransferPayment;
import com.gametop.model.EWalletPayment;
import com.gametop.model.Order;
import com.gametop.model.Payment;
import com.gametop.model.PaymentType;
import com.gametop.model.QrisPayment;
import com.gametop.model.RetailPayment;

/** Factory: membuat objek Payment konkret sesuai metode — hasilnya diperlakukan sebagai Payment (polymorphism). */
public final class PaymentFactory {

    private PaymentFactory() { }

    public static Payment create(PaymentType type, Order order, String channel, String phoneNumber) {
        if (type == null) throw new ValidationException("method", "Pilih metode pembayaran.");
        if (type == PaymentType.QRIS) channel = "QRIS";
        if (!type.supports(channel)) {
            throw new ValidationException("channel", "Pilih " + type.getLabel().toLowerCase() + " yang tersedia.");
        }
        if (type == PaymentType.EWALLET && !EWalletPayment.isValidPhone(phoneNumber)) {
            throw new ValidationException("phoneNumber", "Masukkan nomor HP yang terdaftar di " + PaymentType.channelLabel(channel)
                    + " (contoh: 081234567890).");
        }
        return switch (type) {
            case QRIS -> new QrisPayment(order);
            case BANK_TRANSFER -> new BankTransferPayment(order, channel);
            case EWALLET -> new EWalletPayment(order, channel, phoneNumber);
            case RETAIL -> new RetailPayment(order, channel);
        };
    }
}
