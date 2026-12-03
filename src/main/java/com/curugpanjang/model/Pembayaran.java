package com.curugpanjang.model;

/**
 * Model Pembayaran.
 * Primary Key: idPembayaran
 */
public class Pembayaran {

    private String idPembayaran;
    private String metode;
    private double jumlah;

    public Pembayaran(String idPembayaran, String metode, double jumlah) {
        this.idPembayaran = idPembayaran;
        this.metode = metode;
        this.jumlah = jumlah;
    }

    public Pembayaran() {
    }

    public void setIdPembayaran(String idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public String getMetode() {
        return metode;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void bayar(double jumlah) {
        this.jumlah = jumlah;
        System.out.println("Pembayaran berhasil.");
    }

    @Override
    public String toString() {
        return idPembayaran + " - " + metode + " (Rp " + (int) jumlah + ")";
    }
}
