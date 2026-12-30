package com.gametop.model;

import com.gametop.exception.ValidationException;

import java.math.BigDecimal;

/**
 * TopUpProduct — pilihan nominal & harga top-up pada suatu game.
 * Setiap produk punya varian, mis. MLBB: Diamonds, Weekly Diamond Pass, Starlight, Twilight Pass.
 */
public class TopUpProduct implements Identifiable<Long>, Activatable, Comparable<TopUpProduct> {

    public static final BigDecimal MIN_PRICE = new BigDecimal("1000");
    public static final BigDecimal MAX_PRICE = new BigDecimal("50000000");

    private Long id;
    private Game game;
    private String variant;
    private String productName;
    private String nominal;
    private BigDecimal price;
    private String description;
    private String iconUrl;
    private boolean active = true;

    public TopUpProduct() { }

    public TopUpProduct(Game game, String variant, String productName, String nominal, BigDecimal price, String description) {
        this.game = game;
        updateVariant(variant, null);
        updateDetails(productName, nominal, description);
        updatePrice(price);
    }

    /** Memperbarui harga dengan validasi rentang. */
    public void updatePrice(BigDecimal price) {
        if (price == null) throw new ValidationException("price", "Harga wajib diisi.");
        if (price.compareTo(MIN_PRICE) < 0) throw new ValidationException("price", "Harga minimal Rp1.000.");
        if (price.compareTo(MAX_PRICE) > 0) throw new ValidationException("price", "Harga maksimal Rp50.000.000.");
        this.price = price;
    }

    public void updateDetails(String productName, String nominal, String description) {
        ValidationException errors = new ValidationException();
        if (productName == null || productName.isBlank()) errors.addError("productName", "Nama produk wajib diisi.");
        if (nominal == null || nominal.isBlank()) errors.addError("nominal", "Nominal wajib diisi.");
        errors.throwIfAny();
        this.productName = productName.trim();
        this.nominal = nominal.trim();
        this.description = description == null ? "" : description.trim();
    }

    /** Varian wajib diisi; ikon boleh kosong (memakai ikon mata uang game). */
    public void updateVariant(String variant, String iconUrl) {
        if (variant == null || variant.isBlank()) throw new ValidationException("variant", "Varian wajib diisi.");
        this.variant = variant.trim();
        this.iconUrl = (iconUrl == null || iconUrl.isBlank()) ? null : iconUrl.trim();
    }

    /** Varian utama = top up mata uang game (Diamonds, UC, ...), bukan pass/membership. */
    public boolean isCurrencyVariant() {
        return game != null && variant != null && variant.equalsIgnoreCase(game.getCurrencyName());
    }

    /** Ikon yang ditampilkan: ikon khusus produk, ikon mata uang game, atau ikon pass umum. */
    public String getIcon() {
        if (iconUrl != null && !iconUrl.isBlank()) return iconUrl;
        if (game == null) return "/img/currency/pass.svg";
        return isCurrencyVariant() || "Voucher".equalsIgnoreCase(variant) ? game.getCurrencyIconUrl() : "/img/currency/pass.svg";
    }

    @Override public void activate() { this.active = true; }
    @Override public void deactivate() { this.active = false; }
    @Override public boolean isActive() { return active; }

    /** Produk dapat dibeli jika produk dan game-nya aktif. */
    public boolean isPurchasable() {
        return active && game != null && game.isAvailable();
    }

    /** Urutan natural berdasarkan harga (dipakai Collections.sort / TreeSet). */
    @Override
    public int compareTo(TopUpProduct other) {
        return this.price.compareTo(other.price);
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }
    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getNominal() { return nominal; }
    public void setNominal(String nominal) { this.nominal = nominal; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active) { this.active = active; }
}
