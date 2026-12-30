-- Tambahan slide Winter Event (dijalankan sekali, ditandai di app_meta).
UPDATE banners SET sort_order = sort_order + 1 WHERE sort_order >= 2;
INSERT INTO banners (tag, title, highlight, description, button_text, link_url, image_url, theme, sort_order)
SELECT 'Winter Event 2026', 'Musim dingin, waktunya', 'isi Diamonds & Crystal.',
       'Skin dan hadiah event akhir tahun di Mobile Legends, Genshin Impact, dan Free Fire sudah hadir. Top up sekarang supaya tidak ketinggalan.',
       'Top Up Sekarang', '#catalog', '/img/games/genshin-impact.webp,/img/games/mlbb.webp,/img/games/free-fire.webp', 'WINTER', 2
WHERE NOT EXISTS (SELECT 1 FROM banners WHERE tag = 'Winter Event 2026');
