package com.curugpanjang.dao;

import com.curugpanjang.model.TiketKendaraan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk subclass TiketKendaraan (tabel: tiket + tiket_kendaraan).
 */
public class TiketKendaraanDAO extends TiketDAO {

    public void insert(TiketKendaraan tk) throws SQLException {
        String sqlChild = "INSERT INTO tiket_kendaraan (kode_tiket, jenis_kendaraan) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertBase(conn, tk, "KENDARAAN");
                try (PreparedStatement ps = conn.prepareStatement(sqlChild)) {
                    ps.setString(1, tk.getKodeTiket());
                    ps.setString(2, tk.getJenisKendaraan());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(TiketKendaraan tk) throws SQLException {
        String sqlChild = "UPDATE tiket_kendaraan SET jenis_kendaraan = ? WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                updateBase(conn, tk);
                try (PreparedStatement ps = conn.prepareStatement(sqlChild)) {
                    ps.setString(1, tk.getJenisKendaraan());
                    ps.setString(2, tk.getKodeTiket());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public String generateNextKode() throws SQLException {
        String sql = "SELECT kode_tiket FROM tiket";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kode = rs.getString(1);
                if (kode != null && kode.matches("^TK\\d{1,6}$")) {
                    int num = Integer.parseInt(kode.substring(2));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("TK%03d", maxNum + 1);
    }

    public List<TiketKendaraan> findAllKendaraan() throws SQLException {
        List<TiketKendaraan> list = new ArrayList<>();
        String sql = """
                SELECT t.kode_tiket, t.nama_tiket, t.harga, t.jumlah, tk.jenis_kendaraan
                FROM tiket t
                INNER JOIN tiket_kendaraan tk ON t.kode_tiket = tk.kode_tiket
                ORDER BY t.kode_tiket
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TiketKendaraan(
                        rs.getString("kode_tiket"),
                        rs.getString("nama_tiket"),
                        rs.getDouble("harga"),
                        rs.getInt("jumlah"),
                        rs.getString("jenis_kendaraan")
                ));
            }
        }
        return list;
    }
}
