package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Barang;
import model.DetailPenjualan;

/** DAO untuk DetailPenjualan (tabel detail_penjualan: barang + jumlah + harga_satuan saat transaksi). */
public class DetailPenjualanDAO {

    /** Menyimpan satu detail (beserta snapshot harga_satuan) di dalam transaksi milik PenjualanDAO. */
    public void insert(Connection conn, int penjualanId, DetailPenjualan d) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO detail_penjualan (penjualan_id, barang_id, jumlah, harga_satuan) VALUES (?, ?, ?, ?) RETURNING id")) {
            ps.setInt(1, penjualanId);
            ps.setInt(2, d.getBarang().getId());
            ps.setInt(3, d.getJumlah());
            ps.setDouble(4, d.getHargaSatuan());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); d.setId(rs.getInt(1)); }
        }
    }

    /** id penjualan -> daftar detailnya. {@code barang} = id barang -> objek Barang. */
    public Map<Integer, List<DetailPenjualan>> getAllGrouped(Map<Integer, Barang> barang) throws SQLException {
        Map<Integer, List<DetailPenjualan>> hasil = new HashMap<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, penjualan_id, barang_id, jumlah, harga_satuan FROM detail_penjualan ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Barang b = barang.get(rs.getInt("barang_id"));
                if (b == null) continue;
                DetailPenjualan d = new DetailPenjualan(b, rs.getInt("jumlah"), rs.getDouble("harga_satuan"));
                d.setId(rs.getInt("id"));
                hasil.computeIfAbsent(rs.getInt("penjualan_id"), k -> new ArrayList<>()).add(d);
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return hasil;
    }
}
