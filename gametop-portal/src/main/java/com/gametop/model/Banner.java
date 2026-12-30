package com.gametop.model;

import com.gametop.exception.ValidationException;

import java.time.LocalDateTime;

/** Banner — satu slide promo/event pada carousel di halaman utama, dikelola Admin. */
public class Banner implements Identifiable<Long>, Activatable {

    private Long id;
    private String tag;
    private String title;
    private String highlight;
    private String description;
    private String buttonText;
    private String linkUrl;
    private String imageUrl;
    private BannerTheme theme = BannerTheme.UNGU;
    private int sortOrder;
    private boolean active = true;
    private LocalDateTime createdAt;

    /** Memperbarui isi banner sekaligus memvalidasi input. */
    public void update(String tag, String title, String highlight, String description, String buttonText,
                       String linkUrl, String imageUrl, BannerTheme theme, int sortOrder, boolean active) {
        ValidationException errors = new ValidationException();
        if (title == null || title.isBlank()) errors.addError("title", "Judul banner wajib diisi.");
        else if (title.trim().length() > 80) errors.addError("title", "Judul maksimal 80 karakter.");
        if (tag != null && tag.trim().length() > 40) errors.addError("tag", "Label maksimal 40 karakter.");
        if (highlight != null && highlight.trim().length() > 60) errors.addError("highlight", "Teks sorotan maksimal 60 karakter.");
        if (description != null && description.trim().length() > 220) errors.addError("description", "Deskripsi maksimal 220 karakter.");
        if (buttonText != null && buttonText.trim().length() > 30) errors.addError("buttonText", "Teks tombol maksimal 30 karakter.");
        String link = blankToNull(linkUrl);
        if (link != null && !(link.startsWith("/") || link.startsWith("#") || link.startsWith("https://"))) {
            errors.addError("linkUrl", "Tautan harus diawali / (halaman GameTop), # atau https://.");
        } else if (link != null && (link.startsWith("//") || link.length() > 255)) {
            errors.addError("linkUrl", "Tautan tidak valid.");
        }
        errors.throwIfAny();

        this.tag = blankToNull(tag);
        this.title = title.trim();
        this.highlight = blankToNull(highlight);
        this.description = blankToNull(description);
        this.buttonText = buttonText == null || buttonText.isBlank() ? "Top Up Sekarang" : buttonText.trim();
        this.linkUrl = link == null ? "#catalog" : link;
        this.imageUrl = blankToNull(imageUrl);
        this.theme = theme == null ? BannerTheme.UNGU : theme;
        this.sortOrder = sortOrder;
        this.active = active;
    }

    @Override public void activate() { this.active = true; }
    @Override public void deactivate() { this.active = false; }

    /** Daftar gambar slide: satu gambar, atau 2-3 logo game yang ditumpuk (dipisah koma). */
    public java.util.List<String> getImages() {
        if (imageUrl == null) return java.util.List.of();
        return java.util.Arrays.stream(imageUrl.split(",")).map(String::trim).filter(s -> !s.isEmpty()).limit(3).toList();
    }

    /** Banner tanpa gambar menampilkan kumpulan logo game populer. */
    public boolean isShowcase() {
        return imageUrl == null;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getHighlight() { return highlight; }
    public void setHighlight(String highlight) { this.highlight = highlight; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getButtonText() { return buttonText; }
    public void setButtonText(String buttonText) { this.buttonText = buttonText; }
    public String getLinkUrl() { return linkUrl; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public BannerTheme getTheme() { return theme; }
    public void setTheme(BannerTheme theme) { this.theme = theme; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    @Override public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
