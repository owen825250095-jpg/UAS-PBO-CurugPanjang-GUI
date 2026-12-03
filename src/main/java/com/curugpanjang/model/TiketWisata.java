package com.curugpanjang.model;

/**
 * Concrete subclass TiketWisata extends Tiket.
 * Primary Key (diwarisi): kodeTiket
 */
public class TiketWisata extends Tiket {

    // WNI atau WNA
    private String kategori;

    public TiketWisata(String kodeTiket, String namaTiket, double harga,
                       int jumlah, String kategori) {
        super(kodeTiket, namaTiket, harga, jumlah);
        this.kategori = kategori;
    }

    public TiketWisata() {
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getKategori() {
        return kategori;
    }

    @Override
    public String getTipeTiket() {
        return "WISATA";
    }

    @Override
    public String getDetailKhusus() {
        return "Kategori: " + (kategori != null ? kategori : "-");
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Tiket Wisata");
        System.out.println("Kategori   : " + kategori);
        System.out.println("Nama Tiket : " + getNamaTiket());
        System.out.println("Harga      : Rp " + (int) getHarga());
        System.out.println("Jumlah     : " + getJumlah());
    }
}
