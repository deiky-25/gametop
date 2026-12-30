package com.gametop.service;

import com.gametop.exception.ValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ThreadLocalRandom;

/** Pengecekan dan penyimpanan file gambar unggahan (dipakai bukti bayar dan gambar katalog). */
final class ImageFiles {

    private ImageFiles() {
    }

    /** Ekstensi berdasarkan isi byte pertama file (JPG, PNG, WEBP), atau null jika bukan gambar yang didukung. */
    static String detect(byte[] h) {
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return "jpg";
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') return "png";
        if (h.length >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') return "webp";
        return null;
    }

    /** Validasi lalu simpan file ke folder dir dengan nama prefix-waktu-acak.ext; mengembalikan nama file. */
    static String save(MultipartFile file, Path dir, String prefix, String field, long maxBytes, String maxText) {
        if (file.getSize() > maxBytes) {
            throw new ValidationException(field, "Ukuran file maksimal " + maxText + ".");
        }
        String ext;
        try (InputStream in = file.getInputStream()) {
            ext = detect(in.readNBytes(12));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (ext == null) {
            throw new ValidationException(field, "File harus berupa gambar JPG, PNG, atau WEBP.");
        }
        String name = prefix.replaceAll("[^A-Za-z0-9]", "") + "-" + System.currentTimeMillis()
                + ThreadLocalRandom.current().nextInt(100, 999) + "." + ext;
        try {
            Files.createDirectories(dir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan gambar", e);
        }
        return name;
    }
}
