package com.curugpanjang.dao;

import com.curugpanjang.model.Pembayaran;
import com.curugpanjang.model.Pengunjung;
import com.curugpanjang.model.Petugas;
import com.curugpanjang.model.Tiket;
import com.curugpanjang.model.TiketKendaraan;
import com.curugpanjang.model.TiketWisata;
import com.curugpanjang.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PostgreSQL untuk model Transaksi (tabel: transaksi + transaksi_tiket).
 */
public class TransaksiDAO {

    public String generateNextNoTransaksi() throws SQLException {
        String sql = "SELECT no_transaksi FROM transaksi";
        int maxNum = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String no = rs.getString(1);
                if (no != null && no.matches("^TRX\\d{1,6}$")) {
                    int num = Integer.parseInt(no.substring(3));
                    if (num > maxNum) maxNum = num;
                }
            }
        }
        return String.format("TRX%03d", maxNum + 1);
    }

    /**
     * Menyimpan pengunjung baru (otomatis), pembayaran baru (otomatis),
     * transaksi, dan seluruh detail tiket dalam satu transaksi database atomik.
     */
    public void insertOtomatis(Transaksi trx) throws SQLException {
        String sqlPengunjung = """
                INSERT INTO pengunjung (id_pengunjung, nama, jenis_kelamin)
                VALUES (?, ?, ?)
                ON CONFLICT (id_pengunjung) DO NOTHING
                """;
        String sqlPembayaran = """
                INSERT INTO pembayaran (id_pembayaran, metode, jumlah)
                VALUES (?, ?, ?)
                """;
        String sqlTrx = """
                INSERT INTO transaksi (no_transaksi, tanggal, jam, lokasi, total, id_pengunjung, id_petugas, id_pembayaran)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlDetail = """
                INSERT INTO transaksi_tiket (no_transaksi, kode_tiket, jumlah, subtotal)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double total = trx.getDaftarTiket().isEmpty() ? trx.getTotal() : trx.hitungTotal();

                try (PreparedStatement psPg = conn.prepareStatement(sqlPengunjung)) {
                    psPg.setString(1, trx.getPengunjung().getIdPengunjung());
                    psPg.setString(2, trx.getPengunjung().getNama());
                    psPg.setString(3, trx.getPengunjung().getJenisKelamin());
                    psPg.executeUpdate();
                }

                try (PreparedStatement psPb = conn.prepareStatement(sqlPembayaran)) {
                    psPb.setString(1, trx.getPembayaran().getIdPembayaran());
                    psPb.setString(2, trx.getPembayaran().getMetode());
                    psPb.setDouble(3, total);
                    psPb.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlTrx)) {
                    ps.setString(1, trx.getNoTransaksi());
                    ps.setString(2, trx.getTanggal());
                    ps.setString(3, trx.getJam());
                    ps.setString(4, trx.getLokasi());
                    ps.setDouble(5, total);
                    ps.setString(6, trx.getPengunjung().getIdPengunjung());
                    ps.setString(7, trx.getPetugas().getIdPetugas());
                    ps.setString(8, trx.getPembayaran().getIdPembayaran());
                    ps.executeUpdate();
                }

                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    for (Tiket tiket : trx.getDaftarTiket()) {
                        psDetail.setString(1, trx.getNoTransaksi());
                        psDetail.setString(2, tiket.getKodeTiket());
                        psDetail.setInt(3, tiket.getJumlah());
                        psDetail.setDouble(4, tiket.getSubtotal());
                        psDetail.addBatch();
                    }
                    psDetail.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Transaksi> search(String keyword) throws SQLException {
        List<Transaksi> all = findAll();
        if (keyword == null || keyword.trim().isEmpty()) {
            return all;
        }
        String q = keyword.trim().toLowerCase();
        List<Transaksi> filtered = new ArrayList<>();
        for (Transaksi t : all) {
            if (t.getNoTransaksi().toLowerCase().contains(q)
                    || t.getNamaPengunjung().toLowerCase().contains(q)
                    || t.getNamaPetugas().toLowerCase().contains(q)
                    || t.getMetodePembayaran().toLowerCase().contains(q)) {
                filtered.add(t);
            }
        }
        return filtered;
    }

    public void insert(Transaksi trx) throws SQLException {
        String sqlTrx = """
                INSERT INTO transaksi (no_transaksi, tanggal, jam, lokasi, total, id_pengunjung, id_petugas, id_pembayaran)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlDetail = """
                INSERT INTO transaksi_tiket (no_transaksi, kode_tiket, jumlah, subtotal)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double total = trx.getDaftarTiket().isEmpty() ? trx.getTotal() : trx.hitungTotal();

                try (PreparedStatement ps = conn.prepareStatement(sqlTrx)) {
                    ps.setString(1, trx.getNoTransaksi());
                    ps.setString(2, trx.getTanggal());
                    ps.setString(3, trx.getJam());
                    ps.setString(4, trx.getLokasi());
                    ps.setDouble(5, total);
                    ps.setString(6, trx.getPengunjung().getIdPengunjung());
                    ps.setString(7, trx.getPetugas().getIdPetugas());
                    ps.setString(8, trx.getPembayaran().getIdPembayaran());
                    ps.executeUpdate();
                }

                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    for (Tiket tiket : trx.getDaftarTiket()) {
                        psDetail.setString(1, trx.getNoTransaksi());
                        psDetail.setString(2, tiket.getKodeTiket());
                        psDetail.setInt(3, tiket.getJumlah());
                        psDetail.setDouble(4, tiket.getSubtotal());
                        psDetail.addBatch();
                    }
                    psDetail.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void delete(String noTransaksi) throws SQLException {
        String sqlDetail = "DELETE FROM transaksi_tiket WHERE no_transaksi = ?";
        String sql = "DELETE FROM transaksi WHERE no_transaksi = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    psDetail.setString(1, noTransaksi);
                    psDetail.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, noTransaksi);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Transaksi> findAll() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = """
                SELECT tr.no_transaksi, tr.tanggal, tr.jam, tr.lokasi, tr.total,
                       pg.id_pengunjung, pg.nama AS nama_pengunjung, pg.jenis_kelamin,
                       pt.id_petugas, pt.nama AS nama_petugas, pt.loket,
                       pb.id_pembayaran, pb.metode, pb.jumlah AS jumlah_bayar
                FROM transaksi tr
                INNER JOIN pengunjung pg ON tr.id_pengunjung = pg.id_pengunjung
                INNER JOIN petugas pt ON tr.id_petugas = pt.id_petugas
                INNER JOIN pembayaran pb ON tr.id_pembayaran = pb.id_pembayaran
                ORDER BY tr.tanggal DESC, tr.jam DESC, tr.no_transaksi DESC
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi trx = new Transaksi(
                        rs.getString("no_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("jam"),
                        rs.getString("lokasi"),
                        rs.getDouble("total")
                );
                trx.setPengunjung(new Pengunjung(
                        rs.getString("id_pengunjung"),
                        rs.getString("nama_pengunjung"),
                        rs.getString("jenis_kelamin")
                ));
                trx.setPetugas(new Petugas(
                        rs.getString("id_petugas"),
                        rs.getString("nama_petugas"),
                        rs.getString("loket")
                ));
                trx.setPembayaran(new Pembayaran(
                        rs.getString("id_pembayaran"),
                        rs.getString("metode"),
                        rs.getDouble("jumlah_bayar")
                ));
                trx.setDaftarTiket(findDetailTiket(conn, trx.getNoTransaksi()));
                list.add(trx);
            }
        }
        return list;
    }

    private ArrayList<Tiket> findDetailTiket(Connection conn, String noTransaksi) throws SQLException {
        ArrayList<Tiket> tickets = new ArrayList<>();
        String sql = """
                SELECT t.kode_tiket, t.nama_tiket, t.harga, tt.jumlah, t.tipe_tiket,
                       tw.kategori, tk.jenis_kendaraan
                FROM transaksi_tiket tt
                INNER JOIN tiket t ON tt.kode_tiket = t.kode_tiket
                LEFT JOIN tiket_wisata tw ON t.kode_tiket = tw.kode_tiket
                LEFT JOIN tiket_kendaraan tk ON t.kode_tiket = tk.kode_tiket
                WHERE tt.no_transaksi = ?
                ORDER BY tt.id_detail
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString("kode_tiket");
                    String nama = rs.getString("nama_tiket");
                    double harga = rs.getDouble("harga");
                    int jumlah = rs.getInt("jumlah");
                    String tipe = rs.getString("tipe_tiket");

                    if ("WISATA".equalsIgnoreCase(tipe)) {
                        tickets.add(new TiketWisata(kode, nama, harga, jumlah, rs.getString("kategori")));
                    } else if ("KENDARAAN".equalsIgnoreCase(tipe)) {
                        tickets.add(new TiketKendaraan(kode, nama, harga, jumlah, rs.getString("jenis_kendaraan")));
                    }
                }
            }
        }
        return tickets;
    }
}
