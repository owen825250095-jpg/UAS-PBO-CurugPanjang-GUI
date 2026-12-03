package com.curugpanjang.model;

/**
 * Concrete subclass TiketKendaraan extends Tiket.
 * Primary Key (diwarisi): kodeTiket
 */
public class TiketKendaraan extends Tiket {

    // R2 atau R4
    private String jenisKendaraan;

    public TiketKendaraan(String kodeTiket, String namaTiket, double harga,
                          int jumlah, String jenisKendaraan) {
        super(kodeTiket, namaTiket, harga, jumlah);
        this.jenisKendaraan = jenisKendaraan;
    }

    public TiketKendaraan() {
    }

    public void setJenisKendaraan(String jenisKendaraan) {
        this.jenisKendaraan = jenisKendaraan;
    }

    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    @Override
    public String getTipeTiket() {
        return "KENDARAAN";
    }

    @Override
    public String getDetailKhusus() {
        return "Kendaraan: " + (jenisKendaraan != null ? jenisKendaraan : "-");
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Tiket Kendaraan");
        System.out.println("Jenis Kendaraan : " + jenisKendaraan);
        System.out.println("Nama Tiket      : " + getNamaTiket());
        System.out.println("Harga           : Rp " + (int) getHarga());
        System.out.println("Jumlah          : " + getJumlah());
    }
}
