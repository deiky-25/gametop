package com.gametop.service;

import com.gametop.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Menyimpan foto bukti pembayaran di folder uploads/proofs (bukan folder static, jadi tidak bisa
 * dibuka publik: file hanya dikirim lewat controller ke pemilik pesanan atau Admin).
 * Jenis file dicek dari isi byte pertamanya, bukan hanya dari nama file.
 */
@Service
public class ProofStorageService {

    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> MEDIA_TYPES = Map.of("jpg", "image/jpeg", "png", "image/png", "webp", "image/webp");

    private final Path dir;

    public ProofStorageService(@Value("${gametop.upload-dir}") String uploadDir) {
        this.dir = Path.of(uploadDir, "proofs").toAbsolutePath().normalize();
    }

    public String store(String orderCode, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("proof", "Unggah foto atau screenshot bukti pembayaran.");
        }
        String name = ImageFiles.save(file, dir, orderCode, "proof", MAX_BYTES, "5 MB");
        return name;
    }

    /** Path file bukti, atau null jika nama tidak valid / file tidak ada. */
    public Path resolve(String name) {
        if (name == null || !name.matches("[A-Za-z0-9-]+\\.(jpg|png|webp)")) return null;
        Path p = dir.resolve(name).normalize();
        return p.startsWith(dir) && Files.isRegularFile(p) ? p : null;
    }

    public String mediaType(String name) {
        return MEDIA_TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "application/octet-stream");
    }
}
