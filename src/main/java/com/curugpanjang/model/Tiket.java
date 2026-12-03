package com.curugpanjang.model;

/**
 * Abstract class Tiket (induk dari TiketWisata dan TiketKendaraan).
 * Primary Key: kodeTiket
 */
public abstract class Tiket {

    private String kodeTiket;
    private String namaTiket;
    private double harga;
    private int jumlah;

    public Tiket(String kodeTiket, String namaTiket, double harga, int jumlah) {
        this.kodeTiket = kodeTiket;
        this.namaTiket = namaTiket;
        this.harga = harga;
        this.jumlah = jumlah;
    }

    public Tiket() {
    }

    // Abstract method untuk polymorphism (dari UTS)
    public abstract void tampilkanInfo();

    // Abstract method tambahan untuk menampilkan tipe & detail khusus di GUI TableView
    public abstract String getTipeTiket();

    public abstract String getDetailKhusus();

    public void setKodeTiket(String kodeTiket) {
        this.kodeTiket = kodeTiket;
    }

    public void setNamaTiket(String namaTiket) {
        this.namaTiket = namaTiket;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getKodeTiket() {
        return kodeTiket;
    }

    public String getNamaTiket() {
        return namaTiket;
    }

    public double getHarga() {
        return harga;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getSubtotal() {
        return harga * jumlah;
    }

    @Override
    public String toString() {
        return kodeTiket + " - " + namaTiket + " (Rp " + (int) harga + ")";
    }
}
