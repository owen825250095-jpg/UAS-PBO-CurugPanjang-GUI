package com.curugpanjang.model;

import java.util.ArrayList;

/**
 * Model Transaksi yang mengimplementasikan interface CetakStruk.
 * Primary Key: noTransaksi
 * Association: Pengunjung, Petugas, Pembayaran, dan ArrayList<Tiket> daftarTiket
 */
public class Transaksi implements CetakStruk {

    private String noTransaksi;
    private String tanggal;
    private String jam;
    private String lokasi;
    private double total;

    private ArrayList<Tiket> daftarTiket;

    private Pengunjung pengunjung;
    private Petugas petugas;
    private Pembayaran pembayaran;

    public Transaksi(String noTransaksi, String tanggal, String jam,
                     String lokasi, double total) {
        this.noTransaksi = noTransaksi;
        this.tanggal = tanggal;
        this.jam = jam;
        this.lokasi = lokasi;
        this.total = total;
        this.daftarTiket = new ArrayList<>();
    }

    public Transaksi() {
        this.daftarTiket = new ArrayList<>();
    }

    public void addTiket(Tiket tiket) {
        daftarTiket.add(tiket);
    }

    public double hitungTotal() {
        total = 0;
        for (Tiket tiket : daftarTiket) {
            total += tiket.getSubtotal();
        }
        return total;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public void setJam(String jam) {
        this.jam = jam;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setDaftarTiket(ArrayList<Tiket> daftarTiket) {
        this.daftarTiket = daftarTiket != null ? daftarTiket : new ArrayList<>();
    }

    public void setPengunjung(Pengunjung pengunjung) {
        this.pengunjung = pengunjung;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJam() {
        return jam;
    }

    public String getLokasi() {
        return lokasi;
    }

    public double getTotal() {
        return total;
    }

    public Pengunjung getPengunjung() {
        return pengunjung;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public ArrayList<Tiket> getDaftarTiket() {
        return daftarTiket;
    }

    // Helper untuk TableView GUI
    public String getNamaPengunjung() {
        return pengunjung != null ? pengunjung.getNama() : "-";
    }

    public String getNamaPetugas() {
        return petugas != null ? petugas.getNama() : "-";
    }

    public String getMetodePembayaran() {
        return pembayaran != null ? pembayaran.getMetode() : "-";
    }

    /**
     * Menghasilkan teks struk untuk ditampilkan di GUI maupun dicetak ke console.
     */
    public String generateStrukText() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("          TIKET MASUK WISATA\n");
        sb.append("             CURUG PANJANG\n");
        sb.append("==========================================\n");
        sb.append("No Transaksi : ").append(noTransaksi).append("\n");
        sb.append("Tanggal      : ").append(tanggal).append("\n");
        sb.append("Jam          : ").append(jam).append("\n");
        sb.append("Lokasi       : ").append(lokasi).append("\n");
        sb.append("------------------------------------------\n");

        if (pengunjung != null) {
            sb.append("Nama         : ").append(pengunjung.getNama()).append("\n");
            sb.append("Jenis Kelamin: ").append(pengunjung.getJenisKelamin()).append("\n");
        }

        if (petugas != null) {
            sb.append("Petugas      : ").append(petugas.getNama()).append("\n");
            sb.append("Loket        : ").append(petugas.getLoket()).append("\n");
        }

        sb.append("------------------------------------------\n");

        for (Tiket tiket : daftarTiket) {
            sb.append(tiket.getNamaTiket()).append("\n");
            sb.append(tiket.getJumlah())
              .append(" x Rp ").append((int) tiket.getHarga())
              .append(" = Rp ").append((int) tiket.getSubtotal()).append("\n");

            if (tiket instanceof TiketWisata tw) {
                sb.append("Kategori     : ").append(tw.getKategori()).append("\n");
            }
            if (tiket instanceof TiketKendaraan tk) {
                sb.append("Kendaraan    : ").append(tk.getJenisKendaraan()).append("\n");
            }
            sb.append("\n");
        }

        double grandTotal = daftarTiket.isEmpty() ? total : hitungTotal();

        sb.append("------------------------------------------\n");
        sb.append("TOTAL        : Rp ").append((int) grandTotal).append("\n");

        if (pembayaran != null) {
            sb.append("Pembayaran   : ").append(pembayaran.getMetode()).append("\n");
            sb.append("Bayar        : Rp ").append((int) pembayaran.getJumlah()).append("\n");
        }

        sb.append("==========================================\n");
        sb.append("       TERIMA KASIH SUDAH BERKUNJUNG\n");
        sb.append("==========================================\n");
        return sb.toString();
    }

    @Override
    public void cetakStruk() {
        System.out.println();
        System.out.print(generateStrukText());
    }
}
