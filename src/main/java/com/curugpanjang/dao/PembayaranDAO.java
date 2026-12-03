package com.curugpanjang.dao;

import com.curugpanjang.model.Pembayaran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk model Pembayaran (tabel: pembayaran).
 */
public class PembayaranDAO {

    public void insert(Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pembayaran, metode, jumlah) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPembayaran());
            ps.setString(2, p.getMetode());
            ps.setDouble(3, p.getJumlah());
            ps.executeUpdate();
        }
    }

    public void update(Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET metode = ?, jumlah = ? WHERE id_pembayaran = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getMetode());
            ps.setDouble(2, p.getJumlah());
            ps.setString(3, p.getIdPembayaran());
            ps.executeUpdate();
        }
    }

    public void delete(String idPembayaran) throws SQLException {
        String sqlTrx = "DELETE FROM transaksi WHERE id_pembayaran = ?";
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                    psTrx.setString(1, idPembayaran);
                    psTrx.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, idPembayaran);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Pembayaran findById(String idPembayaran) throws SQLException {
        String sql = "SELECT id_pembayaran, metode, jumlah FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = "SELECT id_pembayaran, metode, jumlah FROM pembayaran ORDER BY id_pembayaran";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT id_pembayaran FROM pembayaran";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.matches("^PB\\d{1,6}$")) {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("PB%03d", maxNum + 1);
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        return new Pembayaran(
                rs.getString("id_pembayaran"),
                rs.getString("metode"),
                rs.getDouble("jumlah")
        );
    }
}
