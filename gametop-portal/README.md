# GameTop: Website Top Up Game (Tubes PBO)

Aplikasi web top-up game berbasis **Java 17 + Spring MVC + Thymeleaf + JDBC murni + MariaDB (XAMPP)**.
Dibuat berdasarkan *Laporan Proposal GameTop* dan *Class Diagram FINAL*.

> Pembayaran memakai **verifikasi manual oleh Admin**, seperti banyak toko top up: pembeli membayar ke nomor VA / QRIS / e-wallet / kode minimarket, lalu **mengunggah foto bukti bayar**. Pesanan baru berstatus *Dibayar* setelah Admin memeriksa bukti dan menekan **Terima Pembayaran** (atau **Tolak** dengan alasan, lalu pembeli bisa mengunggah ulang). Aplikasi tidak tersambung ke payment gateway, jadi nomor VA dan kode QRIS dibuat oleh aplikasi dan tidak ada item game yang dikirim otomatis.

---

## 1. Cara menjalankan

### Prasyarat
- JDK 17
- XAMPP: jalankan **MySQL** (MariaDB) dari XAMPP Control Panel
- NetBeans (sudah membawa Maven) atau Maven 3.9+

### Langkah
1. Cara tercepat: klik dua kali `JALANKAN_PORTAL.bat` di folder utama `gametop`. Atau buka folder `gametop-portal` di **NetBeans** (*File → Open Project*).
2. Cek kredensial database di `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mariadb://localhost:3307/gametop_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=        # isi jika root MariaDB kamu memakai password
   ```
   Database `gametop_db`, semua tabel, dan katalog **277 game / 3.829 produk** **dibuat otomatis** saat aplikasi
   pertama kali dijalankan. **Tidak ada data dummy**: tidak ada transaksi atau pengguna contoh. Database yang sudah ada
   di-upgrade otomatis: kolom baru ditambahkan, dan game/produk baru dari `seed.sql` ditambahkan tanpa menghapus data
   (versi katalog dicatat di tabel `app_meta`). Foto bukti bayar disimpan di folder `uploads/proofs` (tidak ikut ke jar).
3. Klik **Run Project** (F6) di NetBeans. Tombol Run sudah diatur lewat `nbactions.xml` untuk menjalankan `spring-boot:run`. Bisa juga lewat terminal:
   ```powershell
   mvn spring-boot:run
   ```
4. Buka **http://localhost:9090**

### Akun
- **Customer**: daftar sendiri lewat tombol **Daftar** (`/register`).
- **Admin pertama**: `admin@gametop.id` / `admin123`, dibuat otomatis hanya jika belum ada satu pun Admin. Segera ganti password lewat halaman Profil.

---

## 2. Pemetaan rubrik penilaian

| # | Rubrik | Penerapan di kode |
|---|--------|-------------------|
| 1 | **Kesesuaian Class Diagram** | Semua class, atribut, method, dan enum di diagram ada di `model/`: `User`, `Customer`, `Admin`, `UserRole`, `Game`, `TopUpProduct`, `GameAccount`, `Order`, `OrderStatus`, `Payment`, `EWalletPayment`, `BankTransferPayment`, `PaymentStatus`. Ditambah `QrisPayment`, `RetailPayment`, `PaymentType`, dan `SupportTicket` (fitur Bantuan). `PaymentStatus` punya status tambahan `WAITING_VERIFICATION` dan `REJECTED`. Relasinya juga sama: Game 1–0..* TopUpProduct, Customer 1–0..* Order, Order 1–1 GameAccount, Order 1–0..1 Payment. |
| 2 | **Inheritance** | `Customer`/`Admin` **extends** `User`. `QrisPayment`/`BankTransferPayment`/`EWalletPayment`/`RetailPayment` **extends** `Payment`. Hierarki exception: `GameTopException` → `ValidationException`, `BusinessRuleException` → `DuplicateDataException`, `InvalidOrderStateException`, dan seterusnya. `Jdbc*Dao` **extends** `AbstractJdbcDao`. Semua controller **extends** `BaseController`. |
| 3 | **Abstract** | `abstract class User` (`getDashboardPath()`, `getRole()`), `abstract class Payment` (`processPayment()`, `validatePaymentData()`, `getPaymentType()`), `abstract class GameTopException` (`getStatusCode()`, `getTitle()`), `abstract class AbstractJdbcDao<T>` (pola *template method*), `abstract class BaseController`. |
| 4 | **Interface** | `Payable` (diimplementasikan `Payment`), `Activatable` dengan *default method* `toggleActive()` (diimplementasikan `Game` dan `TopUpProduct`), `Validatable` (`GameAccount`), `Identifiable<ID>` (generic), `CrudDao<T,ID>` beserta `UserDao`, `GameDao`, `TopUpProductDao`, `GameAccountDao`, `OrderDao`, `PaymentDao`, dan `RowMapper<T>` (*functional interface*). `TopUpProduct implements Comparable`. |
| 5 | **Java Collection** | `List`/`ArrayList` (hasil query), `Map`/`HashMap`/`LinkedHashMap` (harga termurah per game, pendapatan harian, error per-field), `EnumMap` + `EnumSet` (aturan transisi `OrderStatus`, jumlah pesanan per status), `LinkedHashMap` + `Comparator` (pengelompokan produk per varian: Diamonds, Weekly Diamond Pass, Starlight, ...), `Set`, `Optional`, serta Stream API (`groupingBy`, `counting`, `reduce`). |
| 6 | **Exception** | 9 custom exception di `exception/`. `SQLException` (checked) dibungkus menjadi `DatabaseException`. `NumberFormatException` diubah menjadi `ValidationException`. `try-catch-finally`, `try-with-resources`, `@Transactional(noRollbackFor = PaymentFailedException.class)`, dan penanganan terpusat lewat `GlobalControllerAdvice` (halaman error sesuai kode HTTP). |
| 7 | **MVC** | **Model**: `model/`. **View**: `templates/` (Thymeleaf). **Controller**: `controller/` (controller admin berawalan `Admin...`). Ditambah lapisan **Service** (`service/`, logika bisnis) dan **DAO** (`dao/`, akses data), sesuai Bab 3.2.2 laporan. Controller tidak pernah memanggil DAO secara langsung. |
| 8 | **JDBC** | `dao/AbstractJdbcDao` memakai `java.sql.Connection`, `PreparedStatement`, `ResultSet`, `Statement.RETURN_GENERATED_KEYS`, dan `try-with-resources`. Query JOIN 6 tabel ada di `JdbcOrderDao`. Transaksi manual `setAutoCommit(false)` / `commit()` / `rollback()` ada di `config/DatabaseInitializer`. Pembuatan pesanan (GameAccount + Order) berjalan dalam satu transaksi. Tanpa JPA/Hibernate. |

### Polymorphism (bonus)
- `PaymentFactory.create(...)` mengembalikan tipe `Payment`. Saat `payment.processPayment()` dipanggil, method yang berjalan adalah milik `QrisPayment`, `BankTransferPayment`, `EWalletPayment`, atau `RetailPayment`, tergantung objeknya. Begitu juga `generateReference()`: QRIS membuat payload EMVCo + CRC16, VA membuat nomor 16 digit berprefiks bank, minimarket membuat kode bayar.
- `user.getDashboardPath()` menentukan halaman tujuan setelah login (Admin ke `/admin`, Customer ke `/transactions`).
- `Mappers.user(...)` dan `Mappers.payment(...)` membuat subclass yang tepat dari isi kolom database.

---

## 3. Pemetaan kebutuhan fungsional (Bab 2.3)

| Kode | Fitur | Lokasi |
|------|-------|--------|
| KF-01..05 | Beranda, katalog, detail game/produk, validasi | `HomeController`, `GameController`, `GameAccount.validateData()` |
| KF-06..08 | Registrasi, login, logout | `AuthController`, `AuthService`, `AuthInterceptor` (session dan role) |
| KF-09..12 | Pilih produk, input akun, checkout, buat pesanan | `OrderController`, `OrderService.preview()/create()` |
| KF-13 | Pembayaran: QRIS, Virtual Account (BCA, BNI, BRI, Mandiri, BSI, Permata), E-Wallet + nomor HP (DANA, OVO, GoPay, ShopeePay, LinkAja), Minimarket (Alfamart, Indomaret), batas waktu, unggah bukti bayar, verifikasi Admin (terima/tolak) | `PaymentService.createPayment()/submitProof()/approve()/reject()`, `ProofStorageService`, `PaymentFactory`, `QrCodeService`, `AdminOrderController` (menu **Verifikasi Bayar**) |
| KF-14..15 | Riwayat dan detail transaksi | `/transactions`, `/orders/{kode}` |
| KF-16 | Dashboard admin | `AdminDashboardController`, `DashboardService` |
| — | Banner beranda 4 slide (Buka 24 jam, Winter Event, Battle Royale, Leaderboard) yang bergeser otomatis tiap 4 detik (berhenti saat disorot, bisa digeser manual/geser jari). Isi slide diatur Admin di menu **Banner Promo** (judul, warna, gambar, tautan, urutan, tampil/sembunyi) | `Banner`, `BannerTheme`, `BannerService`, `JdbcBannerDao`, `AdminBannerController` |
| KF-17..24 | CRUD game dan produk; logo game, ikon mata uang, dan ikon produk diunggah sebagai foto (JPG/PNG/WEBP, maks. 2 MB) ke folder `uploads/catalog` | `AdminGameController`, `AdminProductController`, `CatalogImageService` |
| KF-25..27 | Data, detail, dan perubahan status pesanan | `AdminOrderController`, `OrderStatus.canTransitionTo()` |

Aturan bisnis (Bab 2.6) yang dijaga oleh kode:
- Customer wajib login sebelum checkout.
- Produk harus sesuai dengan game tujuan.
- Player ID wajib diisi.
- Harga dikunci saat pesanan dibuat.
- Maksimal satu pembayaran per pesanan (`payments.order_id UNIQUE`, pembayaran ulang memperbarui baris yang sama).
- Customer hanya bisa melihat pesanannya sendiri.
- Status `COMPLETED`/`CANCELLED` bersifat final.
- Game yang sudah punya transaksi tidak bisa dihapus (FK `RESTRICT`), cukup dinonaktifkan.

### Fitur tambahan
**Katalog & varian**
- **277 game** dari 19 kategori, masing-masing dengan banyak pilihan nominal dan varian **Paket Spesial** (Starter Pack, Weekly Pack, Mega Pack). 34 game utama memakai ikon mata uang aslinya (Diamonds MLBB, UC PUBG, Genesis Crystal, Robux, dll.); game lainnya memakai ikon permata / koin / voucher sesuai jenis mata uangnya.
- Produk dikelompokkan per **varian**, misalnya Mobile Legends: Diamonds, Weekly Diamond Pass, Starlight, Twilight Pass; Free Fire: Diamonds, Membership, Booyah Pass; PUBG: UC, Royale Pass, Prime.
- Nomor WhatsApp wajib diisi saat top up (disimpan di `orders.contact_phone`).

**Pusat Bantuan** (`/bantuan`)
- FAQ, panduan tiap metode pembayaran, dan cek status pesanan.
- Pengguna yang login bisa mengirim **tiket** (topik, kode pesanan opsional, pesan). Admin membalas dan menutup tiket di `/admin/support`. Kode: `SupportTicket`, `SupportService`, `HelpController`, `AdminSupportController`, `JdbcSupportTicketDao`.

**Akun pengguna**
- Daftar akun baru di `/register`. Setelah daftar, user langsung masuk.
- Data akun (nama, email, HP, password) hanya bisa diubah pemiliknya lewat halaman Profil. Admin tidak mengelola akun pengguna.
- Di halaman game, user yang sudah login bisa memilih **ID yang pernah dipakai** sekali klik (`dao/JdbcGameAccountDao.findSavedByCustomer`).
- Di detail pesanan ada tombol **Beli lagi dengan data ini** yang mengisi ulang Player ID, Server ID, dan nominal.

**Lainnya**
Cek Transaksi publik, Leaderboard top spender (dengan nama tersamar), Kalkulator Win Rate, pencarian game di katalog, dan grafik pendapatan serta donat status di dashboard admin (SVG tanpa library).

---

## 4. Struktur proyek

```
src/main/java/com/gametop
├── GameTopApplication.java
├── model/       ← entity, enum, interface (Payable, Activatable, ...), record DashboardStats/LeaderboardEntry
├── dao/         ← interface DAO + implementasi JDBC (AbstractJdbcDao, Jdbc*Dao, Mappers)
├── service/     ← logika bisnis (Auth, Game, Product, Order, Payment, Dashboard, PaymentFactory)
├── controller/  ← controller customer + admin (Admin*Controller) + GlobalControllerAdvice
├── exception/   ← custom exception
└── config/      ← AuthInterceptor, WebConfig, DatabaseInitializer, PasswordHasher, ViewHelper
src/main/resources
├── application.properties
├── db/schema.sql, db/seed.sql (katalog game & produk, tanpa transaksi)
├── templates/        ← halaman Thymeleaf (+ fragments/, auth/, admin/)
└── static/           ← css/app.css, js/app.js, img/games/ (ikon game), img/currency/ (ikon mata uang & varian), img/pay/ (logo pembayaran)
```

## 5. Catatan
- Ikon game diambil dari halaman resmi tiap game di Google Play (gambar ikon aplikasi). Valorant dan Google Play Gift Card memakai logo dari Wikimedia Commons, dan Point Blank memakai gambar promosi dari pointblank.id. Semua ikon milik publisher masing-masing dan dipakai hanya untuk tugas kuliah.
- Password disimpan sebagai hash **PBKDF2-HMAC-SHA256** dengan salt.
- Tampilan memakai CSS sendiri dengan warna sesuai rancangan di laporan: latar terang, aksen ungu `#6D50F5`, navy `#1D1A36` untuk hero dan footer, font Plus Jakarta Sans. Tanpa animasi berjalan (tidak ada carousel, marquee, atau countdown). Tidak bergantung pada Bootstrap dan tetap responsif hingga ukuran ponsel.
- Ikon mata uang diambil dari wiki resmi tiap game dan Codashop. Logo bank dan Alfamart ditampilkan sebagai teks berwarna.
- Kode QR dibuat dengan library **ZXing** (`com.google.zxing:core`), satu-satunya dependensi tambahan.
