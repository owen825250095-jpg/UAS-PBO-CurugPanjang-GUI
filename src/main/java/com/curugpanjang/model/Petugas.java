package com.curugpanjang.model;

/**
 * Model Petugas.
 * Primary Key: idPetugas
 */
public class Petugas {

    private String idPetugas;
    private String nama;
    private String loket;

    public Petugas(String idPetugas, String nama, String loket) {
        this.idPetugas = idPetugas;
        this.nama = nama;
        this.loket = loket;
    }

    public Petugas() {
    }

    public void setIdPetugas(String idPetugas) {
        this.idPetugas = idPetugas;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setLoket(String loket) {
        this.loket = loket;
    }

    public String getIdPetugas() {
        return idPetugas;
    }

    public String getNama() {
        return nama;
    }

    public String getLoket() {
        return loket;
    }

    @Override
    public String toString() {
        return idPetugas + " - " + nama + " (" + loket + ")";
    }
}
