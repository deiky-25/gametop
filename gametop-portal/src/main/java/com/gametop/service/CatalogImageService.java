package com.gametop.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Menyimpan gambar katalog yang diunggah Admin (logo game, ikon mata uang, ikon produk)
 * ke folder uploads/catalog. Folder ini dibuka publik lewat URL /uploads/catalog/... (lihat WebConfig).
 */
@Service
public class CatalogImageService {

    public static final String URL_PREFIX = "/uploads/catalog/";
    private static final long MAX_BYTES = 2L * 1024 * 1024;

    private final Path dir;

    public CatalogImageService(@Value("${gametop.upload-dir}") String uploadDir) {
        this.dir = Path.of(uploadDir, "catalog").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException("Folder gambar katalog tidak bisa dibuat: " + dir, e);
        }
    }

    /** Lokasi folder dalam bentuk URI berakhiran "/" agar bisa dipakai sebagai lokasi resource Spring. */
    public String resourceLocation() {
        String uri = dir.toUri().toString();
        return uri.endsWith("/") ? uri : uri + "/";
    }

    /**
     * Simpan gambar jika ada file yang dipilih dan kembalikan URL-nya; jika tidak ada file, kembalikan currentUrl.
     * @param field nama field form, dipakai untuk pesan error
     */
    public String storeOrKeep(MultipartFile file, String currentUrl, String prefix, String field) {
        if (file == null || file.isEmpty()) return currentUrl;
        return URL_PREFIX + ImageFiles.save(file, dir, prefix, field, MAX_BYTES, "2 MB");
    }
}
