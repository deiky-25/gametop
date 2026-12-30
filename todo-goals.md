# GameTop: Tubes Pemrograman Berorientasi Objek

Aplikasi web top up game. Backend **Java 17 + Spring Boot**, akses database **JDBC murni** ke **MySQL/MariaDB XAMPP**.

## Isi folder

| Isi | Fungsi |
|-----|--------|
| `pom.xml`, `nbactions.xml` | Membuat folder ini bisa dibuka dan di-Run langsung di NetBeans |
| `gametop-portal/` | Proyek Java utama (kode aplikasi) |
| `frontend/` | Versi presentasi tanpa server dan database (HTML + CSS + JS hasil ekspor dari portal) |
| `JALANKAN_PORTAL.bat` | Cek MySQL XAMPP, build, jalankan server, buka browser |
| `JALANKAN_FRONTEND.bat` | Buka versi presentasi |
| `gametop_schema.sql` | Struktur database (9 tabel) + katalog 277 game, 3.829 produk. Tanpa data dummy |

## Cara menjalankan

1. Nyalakan MySQL di XAMPP Control Panel.
2. Jika root MySQL memakai password, isi `PASSWORD_MYSQL` di baris atas `JALANKAN_PORTAL.bat`.
3. Klik dua kali `JALANKAN_PORTAL.bat`, lalu tunggu browser terbuka di http://localhost:9090.

### Lewat NetBeans

1. NetBeans: *File → Open Project* → pilih folder `gametop` ini (atau `gametop-portal`), keduanya berikon Maven → *Open Project*.
2. Jika root MySQL memakai password, buka *Other Sources → src/main/resources → application.properties*, ubah baris
   `spring.datasource.password=${DB_PASSWORD:}` menjadi `spring.datasource.password=${DB_PASSWORD:passwordkamu}`.
3. Klik **Run Project** (F6). Tunggu tulisan `Started GameTopApplication` di jendela Output, lalu buka http://localhost:9090.
4. Untuk berhenti, klik tombol kotak merah (Stop) di jendela Output.

Peringatan `WARNING: A restricted method ...` di Output muncul karena JDK bawaan NetBeans versi baru. Aman, abaikan saja.

Database `gametop_db` dibuat otomatis. Import `gametop_schema.sql` di phpMyAdmin hanya perlu kalau ingin mengisi database manual.

Akun:
- Customer: daftar sendiri lewat tombol **Daftar**. Tidak ada akun atau transaksi contoh.
- Admin pertama: `admin@gametop.id` / `admin123` (dibuat otomatis kalau belum ada Admin; ganti password-nya di Profil).

## Ketentuan aplikasi (slide dosen)

- [x] Platform web
- [x] Backend wajib Java (Java 17)
- [x] Frontend bebas (Thymeleaf + CSS + JavaScript)
- [x] DBMS bebas (MySQL/MariaDB XAMPP)

Faktor penilaian:
- [x] Design & interface: warna sesuai laporan (ungu `#6D50F5`, navy `#1D1A36`, latar terang), tanpa animasi berjalan, responsif, ikon 277 game + ikon mata uang tiap game
- [x] Session (authentication & login): login, daftar akun baru (langsung masuk), logout, session cookie, role Customer/Admin lewat `AuthInterceptor`, akun nonaktif tidak bisa login
- [x] Using database: 9 tabel, CRUD game dan produk (dengan varian), status pesanan, tiket bantuan
- [x] Features complexity: varian produk (Diamonds, Weekly Diamond Pass, Starlight, dll.), nomor WhatsApp, pembayaran QRIS (kode QR asli format EMVCo) / Virtual Account 6 bank / E-Wallet + nomor HP / Minimarket dengan batas waktu, unggah bukti bayar + verifikasi Admin (terima/tolak dengan alasan), Pusat Bantuan + tiket yang dibalas Admin, unggah foto logo game / ikon produk di admin, banner beranda 4 slide (termasuk Winter Event) bergeser otomatis (dikelola Admin), ID game tersimpan + Beli lagi, dashboard grafik, leaderboard, cek transaksi, kalkulator win rate
- [x] Bonus Java framework: Spring Boot (Spring MVC)

## Rubrik praktikum (Sabtu, 19 Desember 2026, 09.15 WIB)

Semua file Java ada di `gametop-portal/src/main/java/com/gametop/`.

| No | Rubrik | Di mana |
|----|--------|---------|
| 1 | Kesesuaian Class Diagram | `model/`: User, Customer, Admin, Game, TopUpProduct, GameAccount, Order, Payment, EWalletPayment, BankTransferPayment + enum UserRole, OrderStatus, PaymentStatus. Tambahan: QrisPayment, RetailPayment, PaymentType, SupportTicket |
| 2 | Inheritance | Customer/Admin `extends User`, QrisPayment/BankTransferPayment/EWalletPayment/RetailPayment `extends Payment`, semua exception `extends GameTopException` |
| 3 | Abstract | `User`, `Payment`, `GameTopException`, `dao/AbstractJdbcDao`, `controller/BaseController` |
| 4 | Interface | `model/Payable`, `Activatable`, `Validatable`, `Identifiable`, `dao/CrudDao`, `RowMapper`, 7 interface DAO |
| 5 | Java Collection | List, ArrayList, Map, LinkedHashMap (varian produk), EnumMap, EnumSet, Stream API (`OrderStatus`, `GameController`, `SupportService`, `JdbcOrderDao`) |
| 6 | Exception | 10 class di `exception/`, `SQLException` dibungkus `DatabaseException`, `controller/GlobalControllerAdvice` |
| 7 | MVC | Model `model/`, View `src/main/resources/templates/`, Controller `controller/` (+ `service/`, `dao/`) |
| 8 | JDBC | `dao/AbstractJdbcDao` (Connection, PreparedStatement, ResultSet, generated keys), transaksi commit/rollback di `config/DatabaseInitializer` |

## Checklist sebelum presentasi

- [ ] MySQL XAMPP menyala dan `JALANKAN_PORTAL.bat` berhasil membuka web
- [ ] Daftar akun customer baru (database tidak berisi akun contoh)
- [ ] Coba alur customer: pilih game dan varian, isi Player ID + WhatsApp, checkout, bayar pakai QRIS/VA/e-wallet/minimarket, unggah foto bukti bayar
- [ ] Login Admin → menu **Verifikasi Bayar** → buka pesanan → Terima (atau Tolak dengan alasan) → Proses → Selesai
- [ ] Kirim tiket di halaman Bantuan, lalu balas dari akun Admin
- [ ] Coba alur admin: ubah status pesanan, tambah/edit game dan produk
- [ ] Siapkan `JALANKAN_FRONTEND.bat` sebagai cadangan kalau database bermasalah
