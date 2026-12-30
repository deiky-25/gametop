package com.gametop.model;

import com.gametop.exception.ValidationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Game — informasi game yang tersedia di katalog. */
public class Game implements Identifiable<Long>, Activatable {

    private Long id;
    private String name;
    private String publisher;
    private String category;
    private String description;
    private String imageUrl;
    /** Nama mata uang dalam game (Diamonds, UC, Genesis Crystals, ...) dan ikonnya. */
    private String currencyName;
    private String currencyIcon;
    private boolean active = true;

    /** Relasi 1..* "menyediakan" ke TopUpProduct (diisi oleh service saat dibutuhkan). */
    private final List<TopUpProduct> products = new ArrayList<>();

    public Game() { }

    public Game(String name, String publisher, String category, String description, String imageUrl) {
        updateDetails(name, publisher, category, description, imageUrl);
    }

    /** Memperbarui detail game sekaligus memvalidasi input. */
    public void updateDetails(String name, String publisher, String category, String description, String imageUrl) {
        ValidationException errors = new ValidationException();
        if (name == null || name.isBlank()) errors.addError("name", "Nama game wajib diisi.");
        else if (name.length() > 100) errors.addError("name", "Nama game maksimal 100 karakter.");
        if (publisher == null || publisher.isBlank()) errors.addError("publisher", "Publisher wajib diisi.");
        if (category == null || category.isBlank()) errors.addError("category", "Kategori wajib diisi.");
        errors.throwIfAny();

        this.name = name.trim();
        this.publisher = publisher.trim();
        this.category = category.trim();
        this.description = description == null ? "" : description.trim();
        this.imageUrl = (imageUrl == null || imageUrl.isBlank()) ? "/img/games/default.svg" : imageUrl.trim();
    }

    @Override public void activate() { this.active = true; }
    @Override public void deactivate() { this.active = false; }
    @Override public boolean isActive() { return active; }

    /** Game dapat ditampilkan ke Customer jika aktif. */
    public boolean isAvailable() { return active; }

    public String getSlug() {
        return name == null ? "" : name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    // ===== getter & setter =====
    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getCurrencyName() { return currencyName; }
    public void setCurrencyName(String currencyName) { this.currencyName = currencyName; }
    public String getCurrencyIcon() { return currencyIcon; }
    /** Ikon mata uang untuk ditampilkan; jika kosong memakai gambar game. */
    public String getCurrencyIconUrl() { return (currencyIcon == null || currencyIcon.isBlank()) ? imageUrl : currencyIcon; }
    public void setCurrencyIcon(String currencyIcon) { this.currencyIcon = currencyIcon; }

    /** Mengatur mata uang game (dipakai form Admin). */
    public void updateCurrency(String currencyName, String currencyIcon) {
        if (currencyName == null || currencyName.isBlank()) throw new ValidationException("currencyName", "Nama mata uang wajib diisi.");
        this.currencyName = currencyName.trim();
        this.currencyIcon = (currencyIcon == null || currencyIcon.isBlank()) ? null : currencyIcon.trim();
    }
    public void setActive(boolean active) { this.active = active; }
    public List<TopUpProduct> getProducts() { return Collections.unmodifiableList(products); }
    public void setProducts(List<TopUpProduct> list) { products.clear(); if (list != null) products.addAll(list); }
}
