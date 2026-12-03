package com.curugpanjang.dao;

import com.curugpanjang.model.Petugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk model Petugas (tabel: petugas).
 */
public class PetugasDAO {

    public void insert(Petugas p) throws SQLException {
        String sql = "INSERT INTO petugas (id_petugas, nama, loket) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPetugas());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getLoket());
            ps.executeUpdate();
        }
    }

    public void update(Petugas p) throws SQLException {
        String sql = "UPDATE petugas SET nama = ?, loket = ? WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getLoket());
            ps.setString(3, p.getIdPetugas());
            ps.executeUpdate();
        }
    }

    public void delete(String idPetugas) throws SQLException {
        String sqlTrx = "DELETE FROM transaksi WHERE id_petugas = ?";
        String sql = "DELETE FROM petugas WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                    psTrx.setString(1, idPetugas);
                    psTrx.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, idPetugas);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Petugas findById(String idPetugas) throws SQLException {
        String sql = "SELECT id_petugas, nama, loket FROM petugas WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPetugas);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Petugas> findAll() throws SQLException {
        List<Petugas> list = new ArrayList<>();
        String sql = "SELECT id_petugas, nama, loket FROM petugas ORDER BY id_petugas";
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
        String sql = "SELECT id_petugas FROM petugas";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.matches("^PT\\d{1,6}$")) {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("PT%03d", maxNum + 1);
    }

    private Petugas mapRow(ResultSet rs) throws SQLException {
        return new Petugas(
                rs.getString("id_petugas"),
                rs.getString("nama"),
                rs.getString("loket")
        );
    }
}
