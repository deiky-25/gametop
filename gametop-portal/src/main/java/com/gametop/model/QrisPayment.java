package com.gametop.model;

/**
 * QrisPayment — pembayaran dengan QRIS dinamis.
 * Isi QR mengikuti format EMVCo yang dipakai QRIS (tag-length-value + CRC16),
 * berisi nama merchant, nominal, dan kode pesanan.
 */
public class QrisPayment extends Payment {

    private static final String MERCHANT_NAME = "GAMETOP";
    private static final String MERCHANT_CITY = "JAKARTA";

    public QrisPayment() { }

    public QrisPayment(Order order) {
        super(order);
    }

    @Override
    public boolean validatePaymentData() {
        return validateCommon();
    }

    @Override
    protected String generateReference() {
        String nmid = "ID" + randomDigits(13);
        String merchantAccount = tlv("00", "ID.CO.QRIS.WWW") + tlv("01", "93600914" + randomDigits(10)) + tlv("02", nmid) + tlv("03", "UMI");
        String additional = tlv("01", getOrder().getOrderCode()) + tlv("07", "GT01");
        String payload = tlv("00", "01") + tlv("01", "12") + tlv("26", merchantAccount) + tlv("52", "5816") + tlv("53", "360")
                + tlv("54", getAmount().toBigInteger().toString()) + tlv("58", "ID") + tlv("59", MERCHANT_NAME)
                + tlv("60", MERCHANT_CITY) + tlv("62", additional) + "6304";
        return payload + crc16(payload);
    }

    /** Pembeli scan QR dari aplikasi bank/e-wallet, penyedia QRIS mengirim notifikasi berhasil. */
    @Override
    public boolean processPayment() {
        return confirm();
    }

    @Override public PaymentType getPaymentType() { return PaymentType.QRIS; }
    @Override public String getChannelName() { return "QRIS"; }

    public String getQrPayload() { return getReferenceNumber(); }

    private static String tlv(String tag, String value) {
        return tag + String.format("%02d", value.length()) + value;
    }

    /** CRC16-CCITT (poly 0x1021, init 0xFFFF) sesuai spesifikasi QRIS. */
    static String crc16(String data) {
        int crc = 0xFFFF;
        for (char ch : data.toCharArray()) {
            crc ^= ch << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
            }
        }
        return String.format("%04X", crc & 0xFFFF);
    }
}
