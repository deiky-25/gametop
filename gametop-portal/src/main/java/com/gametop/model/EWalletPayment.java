package com.gametop.model;

/** EWalletPayment — pembayaran melalui aplikasi e-wallet yang terhubung ke nomor HP. */
public class EWalletPayment extends Payment {

    private String providerName;
    private String phoneNumber;

    public EWalletPayment() { }

    public EWalletPayment(Order order, String providerName, String phoneNumber) {
        super(order);
        this.providerName = providerName == null ? null : providerName.toUpperCase();
        this.phoneNumber = normalizePhone(phoneNumber);
    }

    /** 0812..., 62812..., +62 812-... -> 0812... */
    public static String normalizePhone(String phone) {
        if (phone == null) return null;
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.startsWith("62")) digits = "0" + digits.substring(2);
        return digits;
    }

    public static boolean isValidPhone(String phone) {
        String p = normalizePhone(phone);
        return p != null && p.matches("08\\d{8,11}");
    }

    @Override
    public boolean validatePaymentData() {
        return validateCommon() && PaymentType.EWALLET.supports(providerName) && isValidPhone(phoneNumber);
    }

    /** Nomor tagihan yang dikirim ke aplikasi e-wallet pembeli. */
    @Override
    protected String generateReference() {
        return providerName.substring(0, Math.min(3, providerName.length())) + randomDigits(13);
    }

    /** Pembeli menyetujui tagihan di aplikasi e-wallet, saldo terdebet. */
    @Override
    public boolean processPayment() {
        return confirm();
    }

    @Override public PaymentType getPaymentType() { return PaymentType.EWALLET; }
    @Override public String getChannelName() { return providerName; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    /** 081234567890 -> 0812****7890 */
    public String getMaskedPhone() {
        if (phoneNumber == null || phoneNumber.length() < 8) return phoneNumber;
        return phoneNumber.substring(0, 4) + "****" + phoneNumber.substring(phoneNumber.length() - 4);
    }
}
