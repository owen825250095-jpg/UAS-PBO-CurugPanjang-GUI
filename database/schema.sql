-- =====================================================================
-- DATABASE PROYEK UAS PBO: SISTEM TIKET WISATA CURUG PANJANG
-- Database Baru (BUKAN database latihan perkuliahan): db_curug_panjang
-- =====================================================================
-- Langkah 1 (jalankan di pgAdmin / psql sebagai superuser postgres):
--     CREATE DATABASE db_curug_panjang;
--
-- Langkah 2: Connect ke database db_curug_panjang, lalu jalankan script di bawah ini.
-- =====================================================================

-- Hapus tabel jika sudah ada (urutan anak -> induk)
DROP TABLE IF EXISTS transaksi_tiket CASCADE;
DROP TABLE IF EXISTS transaksi CASCADE;
DROP TABLE IF EXISTS tiket_wisata CASCADE;
DROP TABLE IF EXISTS tiket_kendaraan CASCADE;
DROP TABLE IF EXISTS tiket CASCADE;
DROP TABLE IF EXISTS pembayaran CASCADE;
DROP TABLE IF EXISTS petugas CASCADE;
DROP TABLE IF EXISTS pengunjung CASCADE;

-- =====================================================================
-- 1. Tabel pengunjung (Model: Pengunjung)
-- =====================================================================
CREATE TABLE pengunjung (
    id_pengunjung VARCHAR(20) PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    jenis_kelamin VARCHAR(20)  NOT NULL
);

-- =====================================================================
-- 2. Tabel petugas (Model: Petugas)
-- =====================================================================
CREATE TABLE petugas (
    id_petugas VARCHAR(20) PRIMARY KEY,
    nama       VARCHAR(100) NOT NULL,
    loket      VARCHAR(50)  NOT NULL
);

-- =====================================================================
-- 3. Tabel pembayaran (Model: Pembayaran)
-- =====================================================================
CREATE TABLE pembayaran (
    id_pembayaran VARCHAR(20) PRIMARY KEY,
    metode        VARCHAR(50)      NOT NULL,
    jumlah        DOUBLE PRECISION NOT NULL DEFAULT 0
);

-- =====================================================================
-- 4. Tabel tiket (Model Abstract Parent Class: Tiket)
-- =====================================================================
CREATE TABLE tiket (
    kode_tiket VARCHAR(20) PRIMARY KEY,
    nama_tiket VARCHAR(100)     NOT NULL,
    harga      DOUBLE PRECISION NOT NULL,
    jumlah     INTEGER          NOT NULL DEFAULT 1,
    tipe_tiket VARCHAR(30)      NOT NULL -- 'WISATA' atau 'KENDARAAN'
);

-- =====================================================================
-- 5. Tabel tiket_wisata (Model Subclass: TiketWisata extends Tiket)
--    Relasi 1-to-1 Inheritance dengan tabel tiket
-- =====================================================================
CREATE TABLE tiket_wisata (
    kode_tiket VARCHAR(20) PRIMARY KEY,
    kategori   VARCHAR(20) NOT NULL, -- 'WNI' atau 'WNA'
    CONSTRAINT fk_tiket_wisata_tiket
        FOREIGN KEY (kode_tiket) REFERENCES tiket(kode_tiket)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- =====================================================================
-- 6. Tabel tiket_kendaraan (Model Subclass: TiketKendaraan extends Tiket)
--    Relasi 1-to-1 Inheritance dengan tabel tiket
-- =====================================================================
CREATE TABLE tiket_kendaraan (
    kode_tiket      VARCHAR(20) PRIMARY KEY,
    jenis_kendaraan VARCHAR(20) NOT NULL, -- 'R2' atau 'R4'
    CONSTRAINT fk_tiket_kendaraan_tiket
        FOREIGN KEY (kode_tiket) REFERENCES tiket(kode_tiket)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- =====================================================================
-- 7. Tabel transaksi (Model: Transaksi implements CetakStruk)
--    Relasi Association ke pengunjung, petugas, pembayaran
-- =====================================================================
CREATE TABLE transaksi (
    no_transaksi  VARCHAR(30) PRIMARY KEY,
    tanggal       VARCHAR(20)      NOT NULL,
    jam           VARCHAR(20)      NOT NULL,
    lokasi        VARCHAR(100)     NOT NULL,
    total         DOUBLE PRECISION NOT NULL DEFAULT 0,
    id_pengunjung VARCHAR(20)      NOT NULL,
    id_petugas    VARCHAR(20)      NOT NULL,
    id_pembayaran VARCHAR(20)      NOT NULL,
    CONSTRAINT fk_transaksi_pengunjung
        FOREIGN KEY (id_pengunjung) REFERENCES pengunjung(id_pengunjung)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_transaksi_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_transaksi_pembayaran
        FOREIGN KEY (id_pembayaran) REFERENCES pembayaran(id_pembayaran)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =====================================================================
-- 8. Tabel transaksi_tiket (Detail relasi Many-to-Many Transaksi <-> Tiket)
--    Mewakili atribut ArrayList<Tiket> daftarTiket pada class Transaksi
-- =====================================================================
CREATE TABLE transaksi_tiket (
    id_detail    SERIAL PRIMARY KEY,
    no_transaksi VARCHAR(30)      NOT NULL,
    kode_tiket   VARCHAR(20)      NOT NULL,
    jumlah       INTEGER          NOT NULL,
    subtotal     DOUBLE PRECISION NOT NULL,
    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (no_transaksi) REFERENCES transaksi(no_transaksi)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_tiket
        FOREIGN KEY (kode_tiket) REFERENCES tiket(kode_tiket)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =====================================================================
-- DATA AWAL (SEED DATA) SESUAI DATA UTS CURUG PANJANG
-- =====================================================================

-- Data Petugas
INSERT INTO petugas (id_petugas, nama, loket) VALUES
    ('PT001', 'NANDAR PRIHADI', 'POS 1'),
    ('PT002', 'SITI RAHMAWATI', 'POS 2');

-- Data Pengunjung
INSERT INTO pengunjung (id_pengunjung, nama, jenis_kelamin) VALUES
    ('PG001', 'Owen', 'Pria'),
    ('PG002', 'Danil', 'Pria'),
    ('PG003', 'Fahrul', 'Pria');

-- Data Tiket Induk + Subclass TiketWisata
INSERT INTO tiket (kode_tiket, nama_tiket, harga, jumlah, tipe_tiket) VALUES
    ('TW001', 'Tiket Wisata WNI', 17000, 1, 'WISATA'),
    ('TW002', 'Tiket Wisata WNA', 25000, 1, 'WISATA');

INSERT INTO tiket_wisata (kode_tiket, kategori) VALUES
    ('TW001', 'WNI'),
    ('TW002', 'WNA');

-- Data Tiket Induk + Subclass TiketKendaraan
INSERT INTO tiket (kode_tiket, nama_tiket, harga, jumlah, tipe_tiket) VALUES
    ('TK001', 'Tiket Kendaraan R2', 6000, 1, 'KENDARAAN'),
    ('TK002', 'Tiket Kendaraan R4', 10000, 1, 'KENDARAAN');

INSERT INTO tiket_kendaraan (kode_tiket, jenis_kendaraan) VALUES
    ('TK001', 'R2'),
    ('TK002', 'R4');

-- Contoh Data Pembayaran & Transaksi
INSERT INTO pembayaran (id_pembayaran, metode, jumlah) VALUES
    ('PB001', 'QRIS', 44000);

INSERT INTO transaksi (no_transaksi, tanggal, jam, lokasi, total, id_pengunjung, id_petugas, id_pembayaran) VALUES
    ('TRX001', '2026-10-02', '12:36:54', 'Curug Panjang', 44000, 'PG001', 'PT001', 'PB001');

INSERT INTO transaksi_tiket (no_transaksi, kode_tiket, jumlah, subtotal) VALUES
    ('TRX001', 'TW001', 2, 34000),
    ('TRX001', 'TK002', 1, 10000);
