package com.curugpanjang.dao;

import com.curugpanjang.model.Tiket;
import com.curugpanjang.model.TiketKendaraan;
import com.curugpanjang.model.TiketWisata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk abstract class Tiket (tabel induk: tiket).
 * Mendemonstrasikan polymorphism dengan mengembalikan List<Tiket> yang berisi
 * objek konkret TiketWisata dan TiketKendaraan (seperti pola Person -> Seller & Buyer).
 */
public class TiketDAO {

    protected void insertBase(Connection conn, Tiket tiket, String tipeTiket) throws SQLException {
        String sql = "INSERT INTO tiket (kode_tiket, nama_tiket, harga, jumlah, tipe_tiket) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tiket.getKodeTiket());
            ps.setString(2, tiket.getNamaTiket());
            ps.setDouble(3, tiket.getHarga());
            ps.setInt(4, tiket.getJumlah());
            ps.setString(5, tipeTiket);
            ps.executeUpdate();
        }
    }

    protected void updateBase(Connection conn, Tiket tiket) throws SQLException {
        String sql = "UPDATE tiket SET nama_tiket = ?, harga = ?, jumlah = ? WHERE kode_tiket = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tiket.getNamaTiket());
            ps.setDouble(2, tiket.getHarga());
            ps.setInt(3, tiket.getJumlah());
            ps.setString(4, tiket.getKodeTiket());
            ps.executeUpdate();
        }
    }

    public void delete(String kodeTiket) throws SQLException {
        // Hapus detail transaksi terkait dulu agar tidak terblokir FK,
        // lalu hapus tiket induk (ON DELETE CASCADE otomatis hapus tiket_wisata / tiket_kendaraan)
        String sqlDetail = "DELETE FROM transaksi_tiket WHERE kode_tiket = ?";
        String sql = "DELETE FROM tiket WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    psDetail.setString(1, kodeTiket);
                    psDetail.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kodeTiket);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Mengambil semua tiket secara polimorfik (TiketWisata & TiketKendaraan).
     */
    public List<Tiket> findAll() throws SQLException {
        List<Tiket> list = new ArrayList<>();
        String sql = """
                SELECT t.kode_tiket, t.nama_tiket, t.harga, t.jumlah, t.tipe_tiket,
                       tw.kategori, tk.jenis_kendaraan
                FROM tiket t
                LEFT JOIN tiket_wisata tw ON t.kode_tiket = tw.kode_tiket
                LEFT JOIN tiket_kendaraan tk ON t.kode_tiket = tk.kode_tiket
                ORDER BY t.kode_tiket
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tiket tiket = mapPolymorphicRow(rs);
                if (tiket != null) {
                    list.add(tiket);
                }
            }
        }
        return list;
    }

    public Tiket findByKode(String kodeTiket) throws SQLException {
        String sql = """
                SELECT t.kode_tiket, t.nama_tiket, t.harga, t.jumlah, t.tipe_tiket,
                       tw.kategori, tk.jenis_kendaraan
                FROM tiket t
                LEFT JOIN tiket_wisata tw ON t.kode_tiket = tw.kode_tiket
                LEFT JOIN tiket_kendaraan tk ON t.kode_tiket = tk.kode_tiket
                WHERE t.kode_tiket = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeTiket);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPolymorphicRow(rs);
                }
            }
        }
        return null;
    }

    private Tiket mapPolymorphicRow(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_tiket");
        String nama = rs.getString("nama_tiket");
        double harga = rs.getDouble("harga");
        int jumlah = rs.getInt("jumlah");
        String tipe = rs.getString("tipe_tiket");

        if ("WISATA".equalsIgnoreCase(tipe)) {
            return new TiketWisata(kode, nama, harga, jumlah, rs.getString("kategori"));
        } else if ("KENDARAAN".equalsIgnoreCase(tipe)) {
            return new TiketKendaraan(kode, nama, harga, jumlah, rs.getString("jenis_kendaraan"));
        }
        return null;
    }
}
