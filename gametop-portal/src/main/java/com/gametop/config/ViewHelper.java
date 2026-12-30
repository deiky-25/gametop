package com.gametop.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Helper format untuk view Thymeleaf, dipanggil sebagai ${@fmt.rupiah(x)}. */
@Component("fmt")
public class ViewHelper {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM", ID);

    public String rupiah(BigDecimal value) {
        if (value == null) return "Rp0";
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(value);
    }

    public String compact(BigDecimal value) {
        if (value == null) return "0";
        double v = value.doubleValue();
        if (v >= 1_000_000_000) return String.format(ID, "%.1fM", v / 1_000_000_000);
        if (v >= 1_000_000) return String.format(ID, "%.1fjt", v / 1_000_000);
        if (v >= 1_000) return String.format(ID, "%.0frb", v / 1_000);
        return String.valueOf((long) v);
    }

    public String dateTime(LocalDateTime t) {
        return t == null ? "-" : t.format(DATE_TIME);
    }

    public String shortDate(java.time.LocalDate d) {
        return d == null ? "-" : d.format(DATE);
    }

    /** Menyamarkan Player ID untuk halaman publik, mis. 12******89 */
    public String mask(String value) {
        if (value == null || value.length() <= 4) return "****";
        return value.substring(0, 2) + "*".repeat(value.length() - 4) + value.substring(value.length() - 2);
    }
}
