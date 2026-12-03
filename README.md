# Toko Bangunan - Proyek GUI (JavaFX + FXML + CSS + PostgreSQL + BCrypt)

Aplikasi kasir & manajemen inventaris toko bangunan (**P.B. SURYADI**) berbasis **JavaFX (MVC + DAO)** dengan database **PostgreSQL** dan keamanan password **BCrypt**, disusun sesuai ketentuan proyek GUI (TM15).

## Setup (sekali saja)

1. **Database baru**: buat database `toko_bangunan` di pgAdmin (jangan gunakan database latihan), lalu jalankan `sql/schema.sql`.
2. **Koneksi**: sesuaikan `URL`, `USER`, dan `PASSWORD` di `src/main/java/database/PostgreSQLConnection.java` (untuk PostgreSQL lokal, gunakan `jdbc:postgresql://localhost:5432/toko_bangunan` tanpa `?sslmode=require`).
3. **Library (`lib/`)**: `jbcrypt-0.4.jar` dan `postgresql-42.7.14.jar` sudah tersedia di folder `lib/`.
4. **VS Code**: buka `.vscode/launch.json` dan sesuaikan path `--module-path` ke lokasi folder `lib` JavaFX SDK di komputermu.
5. Jalankan **"Seed Data (jalankan sekali)"** (`database.SeedData`) untuk mengisi toko P.B. SURYADI, 22 barang, 2 penjual, dan 2 pembeli.
6. Jalankan **"Toko Bangunan (App)"** (`App` -> `view.MainApp`).

**Login contoh**: `admin@tokobangunan.com` / `Admin@1234` atau `budi@tokobangunan.com` / `Budi@1234`.

## Pemetaan Ketentuan TM15

| Class Diagram | Model (`model/`) | Tabel PostgreSQL | DAO (`database/`) | Controller + UI (`controller/`, `resources/`) |
|---|---|---|---|---|
| `Login` (interface) | `Login` | - | - | `LoginController`, `RegisterController` |
| `User` (abstract) | `User` (+ `id`) | `users` | `UserDAO` | `UserTableController` + `user_table.fxml` |
| `Penjual` | `Penjual` | `penjual` (Joined Table) | `UserDAO` | `UserTableController`, `LoginController`, `RegisterController` |
| `Pembeli` | `Pembeli` | `pembeli` (Joined Table) | `UserDAO` | `UserTableController` |
| `Toko` | `Toko` (+ `id`) | `toko` | `TokoDAO` (`getDefaultToko()`) | Otomatis dipakai di `BarangTableController`, `PenjualanTableController`, dan kop `Invoice.html` |
| `Barang` (abstract) | `Barang` (+ `id`, `stok`) | `barang` | `BarangDAO` | `BarangTableController` + `barang_table.fxml` |
| `Cat`, `Semen`, `Keramik`, `Pipa` | 1 class/jenis | `cat`, `semen`, `keramik`, `pipa` | `BarangDAO` | `BarangTableController` |
| `Perkakas` (abstract) | `Perkakas` | `perkakas` | `BarangDAO` | `BarangTableController` |
| `Paku`, `Palu`, `Obeng` | 1 class/jenis | `paku`, `palu`, `obeng` | `BarangDAO` | `BarangTableController` |
| `Penjualan` | `Penjualan` (+ `id`) | `penjualan` | `PenjualanDAO` | `PenjualanTableController` + `penjualan_table.fxml` + `Invoice.html` |
| `DetailPenjualan` | `DetailPenjualan` (+ `id`) | `detail_penjualan` | `DetailPenjualanDAO` | `PenjualanTableController` |
