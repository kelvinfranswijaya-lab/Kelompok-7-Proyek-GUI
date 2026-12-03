package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Toko;

/** DAO untuk Toko (tabel toko). */
public class TokoDAO {
    private static final String DEFAULT_NAMA = "Toko Bangunan Pak Gondes";
    private static final String DEFAULT_ALAMAT = "Jl. Meruya Ilir Raya No. 47, Jakarta Barat";
    private static final String DEFAULT_TELP = "021-5849210";

    private Toko map(ResultSet rs) throws SQLException {
        Toko t = new Toko(rs.getString("nama_toko"), rs.getString("alamat_toko"), rs.getString("telp_toko"));
        t.setId(rs.getInt("id"));
        return t;
    }

    public List<Toko> getAll() throws SQLException {
        List<Toko> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, nama_toko, alamat_toko, telp_toko FROM toko ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return list;
    }

    /**
     * Mengambil satu toko utama yang dipakai seluruh aplikasi (single-store).
     * Jika tabel toko masih kosong, otomatis membuat data toko default (P.B. SURYADI).
     */
    public Toko getDefaultToko() throws SQLException {
        String sql = "SELECT t.id, t.nama_toko, t.alamat_toko, t.telp_toko "
                + "FROM toko t "
                + "ORDER BY (SELECT COUNT(*) FROM barang b WHERE b.toko_id = t.id) DESC, t.id ASC "
                + "LIMIT 1";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return map(rs);
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        Toko defaultToko = new Toko(DEFAULT_NAMA, DEFAULT_ALAMAT, DEFAULT_TELP);
        insert(defaultToko);
        return defaultToko;
    }

    public void insert(Toko t) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO toko (nama_toko, alamat_toko, telp_toko) VALUES (?, ?, ?) RETURNING id")) {
            ps.setString(1, t.getNamaToko());
            ps.setString(2, t.getAlamatToko());
            ps.setString(3, t.getTelpToko());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); t.setId(rs.getInt(1)); }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }

    public void update(Toko t) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE toko SET nama_toko = ?, alamat_toko = ?, telp_toko = ? WHERE id = ?")) {
            ps.setString(1, t.getNamaToko());
            ps.setString(2, t.getAlamatToko());
            ps.setString(3, t.getTelpToko());
            ps.setInt(4, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            for (String tabel : new String[] {"barang", "penjualan"}) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + tabel + " WHERE toko_id = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) throw new SQLException("Toko ini masih punya data " + tabel + ", tidak bisa dihapus.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM toko WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }
}
