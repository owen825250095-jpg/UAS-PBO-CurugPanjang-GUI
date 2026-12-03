# Proyek UAS PBO — Sistem Informasi Tiket Wisata Curug Panjang (JavaFX + PostgreSQL)

Proyek ini adalah pengembangan lanjutan dari proyek UTS CLI (`UTS-PBO-Struk-Wisata-main`) menjadi aplikasi **GUI berbasis JavaFX (FXML + CSS) dan database PostgreSQL** sesuai ketentuan PPT Dosen.

---

## Pemetaan Ketentuan PPT Dosen

| Ketentuan PPT | Implementasi di Proyek Ini |
|---|---|
| **Model: semua class di class diagram** | `CetakStruk` (interface), `Tiket` (abstract), `TiketWisata`, `TiketKendaraan`, `Pengunjung`, `Petugas`, `Pembayaran`, `Transaksi` |
| **Primary Key di setiap Model** | `kodeTiket` (`Tiket`/`TiketWisata`/`TiketKendaraan`), `idPengunjung`, `idPetugas`, `idPembayaran`, `noTransaksi` |
| **Layout UI (`fxml` + `css`) setiap class (kecuali interface)** | `MainView.fxml`, `PengunjungView.fxml`, `PetugasView.fxml`, `PembayaranView.fxml`, `TiketView.fxml`, `TiketWisataView.fxml`, `TiketKendaraanView.fxml`, `TransaksiView.fxml`, dan `css/style.css` |
| **Abstract class mengikuti pola `Person` -> `Seller` & `Buyer`** | `Tiket` (abstract) punya `TiketView.fxml`, `TiketController.java`, `TiketDAO.java` (polimorfik) + subclass `TiketWisata` & `TiketKendaraan` masing-masing punya FXML, Controller, dan DAO sendiri |
| **DAO (PostgreSQL) setiap class** | `DatabaseConnection`, `PengunjungDAO`, `PetugasDAO`, `PembayaranDAO`, `TiketDAO`, `TiketWisataDAO`, `TiketKendaraanDAO`, `TransaksiDAO` |
| **Controller setiap class** | `MainController`, `PengunjungController`, `PetugasController`, `PembayaranController`, `TiketController`, `TiketWisataController`, `TiketKendaraanController`, `TransaksiController` |
| **Hubungan Antar Tabel (bukan ERD) & Database Baru** | Database baru `db_curug_panjang`, script di `database/schema.sql`, dokumentasi di `database/HUBUNGAN_ANTAR_TABEL.md` |

---

## Cara Setup & Menjalankan di VS Code

### 1. Extension VS Code yang Dibutuhkan
Buka folder `UAS-PBO-CurugPanjang-GUI` di VS Code, lalu install:
- **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- *(Opsional)* **SceneBuilder Extension** jika ingin edit `.fxml` secara visual

### 2. Setup Database PostgreSQL (`db_curug_panjang`)
1. Buka **pgAdmin 4** atau terminal **psql**.
2. Buat database baru bernama `db_curug_panjang`:
   ```sql
   CREATE DATABASE db_curug_panjang;
   ```
3. Pilih database `db_curug_panjang`, lalu jalankan seluruh isi file `database/schema.sql` di Query Tool.
4. Cek kredensial PostgreSQL di `src/main/java/com/curugpanjang/dao/DatabaseConnection.java`:
   - Default URL: `jdbc:postgresql://localhost:5432/db_curug_panjang`
   - Default User: `postgres`
   - Default Password: `postgres` *(ubah sesuai password PostgreSQL di laptop Anda!)*

### 3. Menjalankan Aplikasi di VS Code
- **Cara 1 (Langsung di VS Code):**
  Buka file `src/main/java/com/curugpanjang/App.java`, lalu klik tombol **Run** (atau tekan `F5` menggunakan konfigurasi `.vscode/launch.json`).
- **Cara 2 (Via Maven di Terminal VS Code):**
  ```powershell
  mvn clean javafx:run
  ```
