package com.curugpanjang.dao;

import com.curugpanjang.model.TiketWisata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk subclass TiketWisata (tabel: tiket + tiket_wisata).
 */
public class TiketWisataDAO extends TiketDAO {

    public void insert(TiketWisata tw) throws SQLException {
        String sqlChild = "INSERT INTO tiket_wisata (kode_tiket, kategori) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertBase(conn, tw, "WISATA");
                try (PreparedStatement ps = conn.prepareStatement(sqlChild)) {
                    ps.setString(1, tw.getKodeTiket());
                    ps.setString(2, tw.getKategori());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void update(TiketWisata tw) throws SQLException {
        String sqlChild = "UPDATE tiket_wisata SET kategori = ? WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                updateBase(conn, tw);
                try (PreparedStatement ps = conn.prepareStatement(sqlChild)) {
                    ps.setString(1, tw.getKategori());
                    ps.setString(2, tw.getKodeTiket());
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
                if (kode != null && kode.matches("^TW\\d{1,6}$")) {
                    int num = Integer.parseInt(kode.substring(2));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("TW%03d", maxNum + 1);
    }

    public List<TiketWisata> findAllWisata() throws SQLException {
        List<TiketWisata> list = new ArrayList<>();
        String sql = """
                SELECT t.kode_tiket, t.nama_tiket, t.harga, t.jumlah, tw.kategori
                FROM tiket t
                INNER JOIN tiket_wisata tw ON t.kode_tiket = tw.kode_tiket
                ORDER BY t.kode_tiket
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TiketWisata(
                        rs.getString("kode_tiket"),
                        rs.getString("nama_tiket"),
                        rs.getDouble("harga"),
                        rs.getInt("jumlah"),
                        rs.getString("kategori")
                ));
            }
        }
        return list;
    }
}
