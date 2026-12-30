package com.gametop.config;

import com.gametop.dao.TopUpProductDao;
import com.gametop.dao.UserDao;
import com.gametop.model.Admin;
import com.gametop.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyiapkan database saat aplikasi start, seluruhnya dengan JDBC:
 * 1) membuat tabel (schema.sql) dalam satu transaksi manual (setAutoCommit / commit / rollback),
 * 2) memperbarui database versi lama (kolom baru + katalog baru),
 * 3) mengisi katalog game & produk (seed.sql) jika masih kosong,
 * 4) membuat satu akun Admin awal jika belum ada Admin sama sekali.
 * Tidak ada data transaksi atau customer contoh: semua pesanan berasal dari pengguna sungguhan.
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    /** Kolom yang ditambahkan setelah versi pertama (untuk database lama). */
    private static final String[] MIGRATIONS = {
            "ALTER TABLE games ADD COLUMN IF NOT EXISTS currency_name VARCHAR(50) NOT NULL DEFAULT 'Diamonds' AFTER image_url",
            "ALTER TABLE games ADD COLUMN IF NOT EXISTS currency_icon VARCHAR(255) AFTER currency_name",
            "ALTER TABLE topup_products ADD COLUMN IF NOT EXISTS variant VARCHAR(50) NOT NULL DEFAULT 'Diamonds' AFTER game_id",
            "ALTER TABLE topup_products ADD COLUMN IF NOT EXISTS icon_url VARCHAR(255) AFTER description",
            "ALTER TABLE orders ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(20) AFTER amount",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS expires_at DATETIME AFTER paid_at",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS phone_number VARCHAR(20) AFTER bank_name",
            "ALTER TABLE payments MODIFY reference_number VARCHAR(255)",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS proof_image VARCHAR(255) AFTER phone_number",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS submitted_at DATETIME AFTER proof_image",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS review_note VARCHAR(500) AFTER submitted_at",
            "ALTER TABLE payments ADD COLUMN IF NOT EXISTS reviewed_at DATETIME AFTER review_note"
    };

    /**
     * Versi katalog di db/seed.sql. Naikkan angka ini setiap kali seed.sql ditambah: saat aplikasi
     * dijalankan, game & produk yang belum ada akan ditambahkan tanpa menghapus data yang sudah ada.
     */
    private static final int CATALOG_VERSION = 3;

    private final DataSource dataSource;
    private final UserDao userDao;
    private final TopUpProductDao productDao;

    public DatabaseInitializer(DataSource dataSource, UserDao userDao, TopUpProductDao productDao) {
        this.dataSource = dataSource;
        this.userDao = userDao;
        this.productDao = productDao;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        boolean oldVersion = tableExists("topup_products") && !columnExists("topup_products", "variant");
        runScript("db/schema.sql");
        runMigrations();
        if (oldVersion) upgradeOldDatabase();
        int catalog = catalogVersion();
        if (catalog < CATALOG_VERSION || productDao.count() == 0) {
            runScript("db/seed.sql");
            saveCatalogVersion();
            log.info("Katalog game & produk diperbarui ke versi {}.", CATALOG_VERSION);
        }
        String bannerVersion = meta("banners_seeded");
        if (bannerVersion == null || bannerVersion.equals("1")) {
            runScript("db/banners.sql");
            bannerVersion = "2";
            saveMeta("banners_seeded", bannerVersion);
            log.info("Slide banner awal halaman utama dibuat.");
        }
        if (bannerVersion.equals("2")) {
            runScript("db/banners_v3.sql");
            saveMeta("banners_seeded", "3");
            log.info("Slide Winter Event ditambahkan.");
        }
        migrateGameImages();
        ensureAdmin();
        log.info("Database siap: {} produk aktif.", productDao.countActive());
    }

    /**
     * Database dari versi sebelumnya: tambahkan kolom baru, lalu ganti katalog lama dengan katalog
     * bervarian. Transaksi lama dihapus karena hanya berisi data contoh yang dibuat otomatis.
     */
    private void upgradeOldDatabase() throws SQLException {
        try (Connection con = dataSource.getConnection(); Statement st = con.createStatement()) {
            con.setAutoCommit(false);
            try {
                st.executeUpdate("DELETE FROM payments");
                st.executeUpdate("DELETE FROM orders");
                st.executeUpdate("DELETE FROM game_accounts");
                st.executeUpdate("DELETE FROM topup_products");
                st.executeUpdate("DELETE FROM games");
                int demo = st.executeUpdate("DELETE FROM users WHERE email LIKE '%@demo.id' OR email = 'customer@gametop.id'");
                con.commit();
                log.info("Database versi lama diperbarui: katalog diganti, data contoh & {} akun demo dihapus.", demo);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /** Kolom baru ditambahkan dengan ADD COLUMN IF NOT EXISTS, jadi aman dijalankan setiap start. */
    private void runMigrations() throws SQLException {
        try (Connection con = dataSource.getConnection(); Statement st = con.createStatement()) {
            for (String sql : MIGRATIONS) st.execute(sql);
        }
    }

    private int catalogVersion() throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT meta_value FROM app_meta WHERE meta_key = 'catalog_version'")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Integer.parseInt(rs.getString(1)) : 0;
            }
        }
    }

    private void saveCatalogVersion() throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO app_meta (meta_key, meta_value) VALUES ('catalog_version', ?) "
                             + "ON DUPLICATE KEY UPDATE meta_value = VALUES(meta_value)")) {
            ps.setString(1, String.valueOf(CATALOG_VERSION));
            ps.executeUpdate();
        }
    }

    private String meta(String key) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT meta_value FROM app_meta WHERE meta_key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private void saveMeta(String key, String value) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO app_meta (meta_key, meta_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE meta_value = VALUES(meta_value)")) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }

    private boolean tableExists(String table) throws SQLException {
        return countInfoSchema("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                table) > 0;
    }

    private boolean columnExists(String table, String column) throws SQLException {
        return countInfoSchema("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                table, column) > 0;
    }

    private long countInfoSchema(String sql, String... params) throws SQLException {
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    /** Menjalankan file .sql per statement dalam satu transaksi JDBC. */
    private void runScript(String path) throws IOException, SQLException {
        String script;
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
            current.append(line).append('\n');
            if (trimmed.endsWith(";")) {
                statements.add(current.substring(0, current.lastIndexOf(";")));
                current.setLength(0);
            }
        }

        try (Connection con = dataSource.getConnection()) {
            boolean previous = con.getAutoCommit();
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                for (String sql : statements) st.execute(sql);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(previous);
            }
        }
    }

    /** Jika file gambar game tidak ada lagi, arahkan ke ikon dengan nama slug yang sama atau gambar default. */
    private void migrateGameImages() throws SQLException {
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, image_url FROM games WHERE image_url LIKE '/img/games/%'");
             PreparedStatement update = con.prepareStatement("UPDATE games SET image_url = ? WHERE id = ?")) {
            int changed = 0;
            while (rs.next()) {
                String url = rs.getString(2);
                if (new ClassPathResource("static" + url).exists()) continue;
                String slug = url.substring("/img/games/".length(), url.lastIndexOf('.'));
                String replacement = "/img/games/default.svg";
                for (String ext : List.of(".webp", ".jpg", ".png", ".svg")) {
                    if (new ClassPathResource("static/img/games/" + slug + ext).exists()) {
                        replacement = "/img/games/" + slug + ext;
                        break;
                    }
                }
                update.setString(1, replacement);
                update.setLong(2, rs.getLong(1));
                update.addBatch();
                changed++;
            }
            if (changed > 0) update.executeBatch();
        }
    }

    /** Akun Admin pertama dibuat hanya jika belum ada satu pun Admin (password wajib diganti lewat Profil). */
    private void ensureAdmin() {
        if (userDao.countByRole(UserRole.ADMIN) > 0) return;
        Admin admin = new Admin();
        admin.updateProfile("Admin GameTop", null);
        admin.setEmail("admin@gametop.id");
        admin.setPasswordHash(PasswordHasher.hash("admin123"));
        userDao.save(admin);
        log.warn("Akun Admin awal dibuat -> admin@gametop.id / admin123. Segera ganti password di halaman Profil.");
    }
}
