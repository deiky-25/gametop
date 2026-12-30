-- Slide banner awal di halaman utama (3 slide). Dijalankan sekali saja (ditandai di app_meta),
-- setelah itu Admin bebas mengubah, menonaktifkan, atau menghapusnya di menu Banner Promo.
-- Kolom image_url boleh berisi 2-3 gambar dipisah koma: ditampilkan bertumpuk.
DELETE FROM banners WHERE title IN ('Top up game favoritmu,', 'Musim dingin di Land of Dawn,', 'Sambut tahun baru di Teyvat',
    'Bundle event Free Fire', 'Naikkan rank bareng squad,', 'Bloons TD 6 kini tersedia');
INSERT INTO banners (tag, title, highlight, description, button_text, link_url, image_url, theme, sort_order)
VALUES ('Buka 24 jam', 'Top up game favoritmu,', 'langsung masuk ke akun.',
        'Cukup masukkan Player ID, pilih nominal, lalu bayar pakai QRIS, virtual account, e-wallet, atau minimarket. Tidak perlu login ke akun game.',
        'Pilih Game', '#catalog', '/img/games/genshin-impact.webp,/img/games/mlbb.webp,/img/games/valorant.svg', 'UNGU', 1);
INSERT INTO banners (tag, title, highlight, description, button_text, link_url, image_url, theme, sort_order)
VALUES ('Battle royale', 'Diamond Free Fire mulai Rp1.000,', 'UC PUBG juga ada.',
        'Ada juga Blood Strike, Delta Force, dan Sausage Man. Nominal kecil sampai paket besar tersedia.',
        'Lihat Semua', '/games?category=Battle%20Royale', '/img/games/pubg-mobile.webp,/img/games/free-fire.webp,/img/games/blood-strike.webp', 'SUNSET', 2);
INSERT INTO banners (tag, title, highlight, description, button_text, link_url, image_url, theme, sort_order)
VALUES ('Leaderboard', 'Lihat siapa yang paling sering', 'top up bulan ini.',
        'Setiap transaksi yang berhasil masuk ke papan peringkat. Nama ditampilkan sebagian supaya tetap privat.',
        'Buka Leaderboard', '/leaderboard', '/img/games/roblox.webp,/img/games/honkai-star-rail.webp,/img/games/efootball.webp', 'HIJAU', 3);
