package com.gametop.model;

import java.util.List;
import java.util.Map;

/** Jenis pembayaran — disimpan di kolom payments.payment_type. */
public enum PaymentType {
    QRIS("QRIS", "Scan dari aplikasi bank atau e-wallet apa pun", List.of("QRIS"), 15),
    BANK_TRANSFER("Virtual Account", "Transfer ke nomor virtual account", List.of("BCA", "BNI", "BRI", "MANDIRI", "BSI", "PERMATA"), 24 * 60),
    EWALLET("E-Wallet", "Bayar lewat aplikasi e-wallet", List.of("DANA", "OVO", "GOPAY", "SHOPEEPAY", "LINKAJA"), 15),
    RETAIL("Minimarket", "Bayar tunai di kasir minimarket", List.of("ALFAMART", "INDOMARET"), 24 * 60);

    /** Nama tampilan kanal (Java Collection: Map). */
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("QRIS", "QRIS"), Map.entry("BCA", "BCA"), Map.entry("BNI", "BNI"), Map.entry("BRI", "BRI"),
            Map.entry("MANDIRI", "Mandiri"), Map.entry("BSI", "BSI"), Map.entry("PERMATA", "Permata Bank"),
            Map.entry("DANA", "DANA"), Map.entry("OVO", "OVO"), Map.entry("GOPAY", "GoPay"),
            Map.entry("SHOPEEPAY", "ShopeePay"), Map.entry("LINKAJA", "LinkAja"),
            Map.entry("ALFAMART", "Alfamart"), Map.entry("INDOMARET", "Indomaret"));

    /** Logo kanal yang tersedia sebagai gambar; kanal lain ditampilkan sebagai teks berwarna. */
    private static final Map<String, String> LOGOS = Map.ofEntries(
            Map.entry("QRIS", "/img/pay/qris.webp"), Map.entry("DANA", "/img/pay/dana.webp"), Map.entry("OVO", "/img/pay/ovo.webp"),
            Map.entry("GOPAY", "/img/pay/gopay.svg"), Map.entry("SHOPEEPAY", "/img/pay/shopeepay.webp"), Map.entry("LINKAJA", "/img/pay/linkaja.webp"),
            Map.entry("INDOMARET", "/img/pay/indomaret.webp"), Map.entry("ALFAMART", "/img/pay/alfamart.png"),
            Map.entry("BCA", "/img/pay/bca.png"), Map.entry("BNI", "/img/pay/bni.png"), Map.entry("BRI", "/img/pay/bri.png"),
            Map.entry("MANDIRI", "/img/pay/mandiri.png"), Map.entry("BSI", "/img/pay/bsi.png"), Map.entry("PERMATA", "/img/pay/permata.png"));

    private final String label;
    private final String description;
    private final List<String> channels;
    private final int validityMinutes;

    PaymentType(String label, String description, List<String> channels, int validityMinutes) {
        this.label = label;
        this.description = description;
        this.channels = channels;
        this.validityMinutes = validityMinutes;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
    public List<String> getChannels() { return channels; }
    /** Batas waktu pembayaran setelah kode bayar dibuat. */
    public int getValidityMinutes() { return validityMinutes; }

    public boolean supports(String channel) {
        return channel != null && channels.contains(channel.toUpperCase());
    }

    public static String channelLabel(String channel) {
        return channel == null ? "-" : LABELS.getOrDefault(channel.toUpperCase(), channel);
    }

    public static String channelLogo(String channel) {
        return channel == null ? null : LOGOS.get(channel.toUpperCase());
    }
}
