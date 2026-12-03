package com.curugpanjang.model;

/**
 * Model Pengunjung.
 * Primary Key: idPengunjung
 */
public class Pengunjung {

    private String idPengunjung;
    private String nama;
    private String jenisKelamin;

    public Pengunjung(String idPengunjung, String nama, String jenisKelamin) {
        this.idPengunjung = idPengunjung;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
    }

    public Pengunjung() {
    }

    public void setIdPengunjung(String idPengunjung) {
        this.idPengunjung = idPengunjung;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getIdPengunjung() {
        return idPengunjung;
    }

    public String getNama() {
        return nama;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    @Override
    public String toString() {
        return idPengunjung + " - " + nama + " (" + jenisKelamin + ")";
    }
}
