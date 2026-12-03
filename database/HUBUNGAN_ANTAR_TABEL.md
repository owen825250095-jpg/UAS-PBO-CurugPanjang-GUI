# Hubungan Antar Tabel (Relational Table Schema) — Database `db_curug_panjang`

> **Catatan sesuai ketentuan PPT Dosen:**
> - Dokumen ini adalah **Hubungan Antar Tabel (Relational Schema)**, **BUKAN ERD**.
> - Menggunakan database baru: **`db_curug_panjang`** (tidak menggunakan database latihan perkuliahan).

---

## 1. Diagram Hubungan Antar Tabel

```mermaid
flowchart LR
    pengunjung["<b>pengunjung</b><br/>🔑 id_pengunjung (PK)<br/>nama<br/>jenis_kelamin"]
    petugas["<b>petugas</b><br/>🔑 id_petugas (PK)<br/>nama<br/>loket"]
    pembayaran["<b>pembayaran</b><br/>🔑 id_pembayaran (PK)<br/>metode<br/>jumlah"]

    transaksi["<b>transaksi</b><br/>🔑 no_transaksi (PK)<br/>tanggal<br/>jam<br/>lokasi<br/>total<br/>🔗 id_pengunjung (FK)<br/>🔗 id_petugas (FK)<br/>🔗 id_pembayaran (FK)"]

    transaksi_tiket["<b>transaksi_tiket</b><br/>🔑 id_detail (PK)<br/>🔗 no_transaksi (FK)<br/>🔗 kode_tiket (FK)<br/>jumlah<br/>subtotal"]

    tiket["<b>tiket</b><br/>🔑 kode_tiket (PK)<br/>nama_tiket<br/>harga<br/>jumlah<br/>tipe_tiket"]

    tiket_wisata["<b>tiket_wisata</b><br/>🔑🔗 kode_tiket (PK, FK)<br/>kategori"]

    tiket_kendaraan["<b>tiket_kendaraan</b><br/>🔑🔗 kode_tiket (PK, FK)<br/>jenis_kendaraan"]

    pengunjung -->|"1 : N"| transaksi
    petugas -->|"1 : N"| transaksi
    pembayaran -->|"1 : 1"| transaksi
    transaksi -->|"1 : N"| transaksi_tiket
    tiket -->|"1 : N"| transaksi_tiket
    tiket -->|"1 : 1 (Inheritance)"| tiket_wisata
    tiket -->|"1 : 1 (Inheritance)"| tiket_kendaraan
```

---

## 2. Daftar Tabel, Primary Key (PK), dan Foreign Key (FK)

| No | Nama Tabel | Model Java | Primary Key (PK) | Foreign Key (FK) | Kolom Lainnya |
|---|---|---|---|---|---|
| 1 | `pengunjung` | `Pengunjung` | `id_pengunjung` | — | `nama`, `jenis_kelamin` |
| 2 | `petugas` | `Petugas` | `id_petugas` | — | `nama`, `loket` |
| 3 | `pembayaran` | `Pembayaran` | `id_pembayaran` | — | `metode`, `jumlah` |
| 4 | `tiket` | `Tiket` *(abstract)* | `kode_tiket` | — | `nama_tiket`, `harga`, `jumlah`, `tipe_tiket` |
| 5 | `tiket_wisata` | `TiketWisata` *(extends Tiket)* | `kode_tiket` | `kode_tiket` → `tiket(kode_tiket)` | `kategori` |
| 6 | `tiket_kendaraan` | `TiketKendaraan` *(extends Tiket)* | `kode_tiket` | `kode_tiket` → `tiket(kode_tiket)` | `jenis_kendaraan` |
| 7 | `transaksi` | `Transaksi` *(implements CetakStruk)* | `no_transaksi` | `id_pengunjung` → `pengunjung(id_pengunjung)`<br/>`id_petugas` → `petugas(id_petugas)`<br/>`id_pembayaran` → `pembayaran(id_pembayaran)` | `tanggal`, `jam`, `lokasi`, `total` |
| 8 | `transaksi_tiket` | *(Association `ArrayList<Tiket>`)* | `id_detail` | `no_transaksi` → `transaksi(no_transaksi)`<br/>`kode_tiket` → `tiket(kode_tiket)` | `jumlah`, `subtotal` |

---

## 3. Penjelasan Relasi Antar Tabel

1. **`pengunjung` (1) → `transaksi` (N)**
   - Satu pengunjung dapat melakukan banyak transaksi pembelian tiket (`transaksi.id_pengunjung` merujuk ke `pengunjung.id_pengunjung`).
2. **`petugas` (1) → `transaksi` (N)**
   - Satu petugas loket dapat melayani banyak transaksi (`transaksi.id_petugas` merujuk ke `petugas.id_petugas`).
3. **`pembayaran` (1) → `transaksi` (1)**
   - Setiap transaksi memiliki satu data pembayaran (`transaksi.id_pembayaran` merujuk ke `pembayaran.id_pembayaran`).
4. **`transaksi` (1) → `transaksi_tiket` (N) ← `tiket` (1)**
   - Satu transaksi dapat membeli banyak jenis tiket (`ArrayList<Tiket> daftarTiket`), dan satu jenis tiket dapat muncul di banyak transaksi. Relasi Many-to-Many ini dipecah menjadi tabel detail `transaksi_tiket`.
5. **`tiket` (1) → `tiket_wisata` (1) & `tiket` (1) → `tiket_kendaraan` (1)**
   - Merepresentasikan **Inheritance (Table-per-Subclass)** dari abstract parent class `Tiket` ke subclass `TiketWisata` dan `TiketKendaraan` menggunakan `kode_tiket` sebagai Primary Key sekaligus Foreign Key (`ON DELETE CASCADE`).
