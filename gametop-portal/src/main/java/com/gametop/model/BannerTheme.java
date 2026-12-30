package com.gametop.model;

/** «enumeration» Warna latar slide banner di halaman utama. */
public enum BannerTheme {
    UNGU("Ungu GameTop"),
    WINTER("Winter (biru es)"),
    SUNSET("Sunset (oranye)"),
    SAKURA("Sakura (merah muda)"),
    HIJAU("Hijau"),
    MALAM("Malam (gelap)");

    private final String label;

    BannerTheme(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    /** Nama kelas CSS, misalnya "theme-winter". */
    public String getCssClass() { return "theme-" + name().toLowerCase(); }
}
