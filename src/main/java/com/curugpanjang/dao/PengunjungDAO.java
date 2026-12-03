package com.curugpanjang.dao;

import com.curugpanjang.model.Pengunjung;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk model Pengunjung (tabel: pengunjung).
 */
public class PengunjungDAO {

    public void insert(Pengunjung p) throws SQLException {
        String sql = "INSERT INTO pengunjung (id_pengunjung, nama, jenis_kelamin) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPengunjung());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenisKelamin());
            ps.executeUpdate();
        }
    }

    public void update(Pengunjung p) throws SQLException {
        String sql = "UPDATE pengunjung SET nama = ?, jenis_kelamin = ? WHERE id_pengunjung = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getJenisKelamin());
            ps.setString(3, p.getIdPengunjung());
            ps.executeUpdate();
        }
    }

    public void delete(String idPengunjung) throws SQLException {
        String sqlTrx = "DELETE FROM transaksi WHERE id_pengunjung = ?";
        String sql = "DELETE FROM pengunjung WHERE id_pengunjung = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                    psTrx.setString(1, idPengunjung);
                    psTrx.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, idPengunjung);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Pengunjung findById(String idPengunjung) throws SQLException {
        String sql = "SELECT id_pengunjung, nama, jenis_kelamin FROM pengunjung WHERE id_pengunjung = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengunjung);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pengunjung> findAll() throws SQLException {
        List<Pengunjung> list = new ArrayList<>();
        String sql = "SELECT id_pengunjung, nama, jenis_kelamin FROM pengunjung ORDER BY id_pengunjung";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Pengunjung> search(String keyword) throws SQLException {
        List<Pengunjung> list = new ArrayList<>();
        String sql = "SELECT id_pengunjung, nama, jenis_kelamin FROM pengunjung "
                   + "WHERE LOWER(id_pengunjung) LIKE ? OR LOWER(nama) LIKE ? ORDER BY id_pengunjung";
        String pattern = "%" + keyword.toLowerCase() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT id_pengunjung FROM pengunjung";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.matches("^PG\\d{1,6}$")) {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("PG%03d", maxNum + 1);
    }

    private Pengunjung mapRow(ResultSet rs) throws SQLException {
        return new Pengunjung(
                rs.getString("id_pengunjung"),
                rs.getString("nama"),
                rs.getString("jenis_kelamin")
        );
    }
}
