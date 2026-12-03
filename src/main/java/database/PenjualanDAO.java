package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Barang;
import model.DetailPenjualan;
import model.Pembeli;
import model.Penjual;
import model.Penjualan;
import model.Toko;

/** DAO untuk Penjualan (tabel penjualan) beserta DetailPenjualan-nya (lewat DetailPenjualanDAO). */
public class PenjualanDAO {
    private final DetailPenjualanDAO detailDAO = new DetailPenjualanDAO();

    public int count() throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM penjualan");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }

    /** Nomor nota 11 karakter: N + yyMMdd + 4 digit urut, mis. N2611190001. */
    private String generateNoNota(Connection conn) throws SQLException {
        String prefix = "N" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        try (PreparedStatement ps = conn.prepareStatement("SELECT MAX(no_nota) FROM penjualan WHERE no_nota LIKE ?")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String max = rs.getString(1);
                int next = (max == null) ? 1 : Integer.parseInt(max.substring(prefix.length())) + 1;
                return prefix + String.format("%04d", next);
            }
        }
    }

    public List<Penjualan> getAll() throws SQLException {
        UserDAO userDAO = new UserDAO();
        Map<Integer, Penjual> penjual = new HashMap<>();
        for (Penjual p : userDAO.getPenjual()) penjual.put(p.getId(), p);
        Map<Integer, Pembeli> pembeli = new HashMap<>();
        for (Pembeli p : userDAO.getPembeli()) pembeli.put(p.getId(), p);
        Map<Integer, Toko> toko = new HashMap<>();
        for (Toko t : new TokoDAO().getAll()) toko.put(t.getId(), t);
        Map<Integer, Barang> barang = new HashMap<>();
        for (Barang b : new BarangDAO().getAll()) barang.put(b.getId(), b);
        Map<Integer, List<DetailPenjualan>> detail = detailDAO.getAllGrouped(barang);

        List<Penjualan> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, nomor_transaksi, no_nota, tanggal_waktu, kuantitas, penjual_id, pembeli_id, toko_id "
                     + "FROM penjualan ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Penjualan pj = new Penjualan(
                        rs.getString("no_nota"),
                        Penjualan.formatTanggal(rs.getTimestamp("tanggal_waktu").toLocalDateTime()),
                        penjual.get(rs.getInt("penjual_id")),
                        pembeli.get(rs.getInt("pembeli_id")),
                        toko.get(rs.getInt("toko_id")));
                pj.setId(rs.getInt("id"));
                pj.setNomorTransaksi(rs.getInt("nomor_transaksi"));
                for (DetailPenjualan d : detail.getOrDefault(pj.getId(), new ArrayList<>())) {
                    pj.getListDetail().add(d);
                }
                list.add(pj);
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return list;
    }

    /** Simpan penjualan + detail (termasuk harga_satuan) + kurangi stok dalam satu transaksi. */
    public void insert(Penjualan pj) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (DetailPenjualan d : pj.getListDetail()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE barang SET stok = stok - ? WHERE id = ? AND stok >= ?")) {
                        ps.setInt(1, d.getJumlah());
                        ps.setInt(2, d.getBarang().getId());
                        ps.setInt(3, d.getJumlah());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok " + d.getBarang().getNamaBarang() + " tidak cukup.");
                        }
                    }
                }
                int nomor;
                try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(nomor_transaksi), 0) + 1 FROM penjualan");
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    nomor = rs.getInt(1);
                }
                String noNota = pj.getNoNota().isEmpty() ? generateNoNota(conn) : pj.getNoNota();
                int id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO penjualan (nomor_transaksi, no_nota, tanggal_waktu, kuantitas, penjual_id, pembeli_id, toko_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id")) {
                    ps.setInt(1, nomor);
                    ps.setString(2, noNota);
                    ps.setTimestamp(3, Timestamp.valueOf(Penjualan.parseTanggal(pj.getTanggalWaktu())));
                    ps.setInt(4, pj.hitungTotalJumlah());
                    ps.setInt(5, pj.getPenjual().getId());
                    ps.setInt(6, pj.getPembeli().getId());
                    ps.setInt(7, pj.getToko().getId());
                    try (ResultSet rs = ps.executeQuery()) { rs.next(); id = rs.getInt(1); }
                }
                for (DetailPenjualan d : pj.getListDetail()) detailDAO.insert(conn, id, d);
                conn.commit();
                pj.setId(id);
                pj.setNomorTransaksi(nomor);
                pj.setNoNota(noNota);
            } catch (SQLException e) {
                conn.rollback();
                throw PostgreSQLConnection.friendly(e);
            }
        }
    }

    /** Hapus penjualan dan kembalikan stok barang (detail ikut terhapus lewat ON DELETE CASCADE). */
    public void delete(Penjualan pj) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE barang b SET stok = b.stok + d.jumlah FROM detail_penjualan d "
                        + "WHERE d.barang_id = b.id AND d.penjualan_id = ?")) {
                    ps.setInt(1, pj.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM penjualan WHERE id = ?")) {
                    ps.setInt(1, pj.getId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw PostgreSQLConnection.friendly(e);
            }
        }
    }
}
