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
import model.Cat;
import model.Keramik;
import model.Obeng;
import model.Paku;
import model.Palu;
import model.Perkakas;
import model.Pipa;
import model.Semen;

/**
 * DAO untuk Barang (abstract) beserta seluruh subclass-nya (Cat, Semen, Keramik, Pipa, Paku, Palu, Obeng).
 * Tabel barang (induk) + satu tabel per subclass (Joined Table); kolom jenis menentukan class yang dibuat.
 */
public class BarangDAO {
    private static final String BASE_SELECT =
        "SELECT b.id, b.toko_id, b.jenis, b.nama_barang, b.merek, b.satuan, b.harga, b.stok, "
        + "c.warna, c.volume_liter, s.berat_kg, s.tipe AS tipe_semen, "
        + "k.ukuran AS ukuran_keramik, k.motif, p.diameter, p.panjang_meter, "
        + "pk.bahan, pa.ukuran AS ukuran_paku, pl.berat_gram, o.tipe_mata "
        + "FROM barang b "
        + "LEFT JOIN cat c ON c.barang_id = b.id "
        + "LEFT JOIN semen s ON s.barang_id = b.id "
        + "LEFT JOIN keramik k ON k.barang_id = b.id "
        + "LEFT JOIN pipa p ON p.barang_id = b.id "
        + "LEFT JOIN perkakas pk ON pk.barang_id = b.id "
        + "LEFT JOIN paku pa ON pa.barang_id = b.id "
        + "LEFT JOIN palu pl ON pl.barang_id = b.id "
        + "LEFT JOIN obeng o ON o.barang_id = b.id ";

    private Barang map(ResultSet rs) throws SQLException {
        String nama = rs.getString("nama_barang");
        String merek = rs.getString("merek");
        double harga = rs.getDouble("harga");
        Barang b;
        switch (rs.getString("jenis")) {
            case "Cat":     b = new Cat(nama, merek, harga, rs.getString("warna"), rs.getDouble("volume_liter")); break;
            case "Semen":   b = new Semen(nama, merek, harga, rs.getDouble("berat_kg"), rs.getString("tipe_semen")); break;
            case "Keramik": b = new Keramik(nama, merek, harga, rs.getString("ukuran_keramik"), rs.getString("motif")); break;
            case "Pipa":    b = new Pipa(nama, merek, harga, rs.getString("diameter"), rs.getDouble("panjang_meter")); break;
            case "Paku":    b = new Paku(nama, merek, harga, rs.getString("bahan"), rs.getString("ukuran_paku")); break;
            case "Palu":    b = new Palu(nama, merek, harga, rs.getString("bahan"), rs.getInt("berat_gram")); break;
            case "Obeng":   b = new Obeng(nama, merek, harga, rs.getString("bahan"), rs.getString("tipe_mata")); break;
            default: throw new SQLException("Jenis barang tidak dikenal: " + rs.getString("jenis"));
        }
        b.setId(rs.getInt("id"));
        b.setSatuan(rs.getString("satuan"));
        b.setStok(rs.getInt("stok"));
        return b;
    }

    // ===== READ =====
    public List<Barang> getAll() throws SQLException { return query("ORDER BY b.id", -1); }

    public List<Barang> getByToko(int tokoId) throws SQLException { return query("WHERE b.toko_id = ? ORDER BY b.id", tokoId); }

    private List<Barang> query(String tail, int param) throws SQLException {
        List<Barang> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SELECT + tail)) {
            if (param >= 0) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return list;
    }

    /** id barang -> id toko pemiliknya (relasi Toko o--- Barang). */
    public Map<Integer, Integer> getTokoIds() throws SQLException {
        Map<Integer, Integer> m = new HashMap<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, toko_id FROM barang");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) m.put(rs.getInt(1), rs.getInt(2));
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return m;
    }

    // ===== CREATE =====
    public void insert(Barang b, int tokoId) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO barang (toko_id, jenis, nama_barang, merek, satuan, harga, stok) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id")) {
                    ps.setInt(1, tokoId);
                    ps.setString(2, b.getClass().getSimpleName());
                    ps.setString(3, b.getNamaBarang());
                    ps.setString(4, b.getMerek());
                    ps.setString(5, b.getSatuan());
                    ps.setDouble(6, b.getHarga());
                    ps.setInt(7, b.getStok());
                    try (ResultSet rs = ps.executeQuery()) { rs.next(); id = rs.getInt(1); }
                }
                insertChild(conn, b, id);
                conn.commit();
                b.setId(id);
            } catch (SQLException e) {
                conn.rollback();
                throw PostgreSQLConnection.friendly(e);
            }
        }
    }

    private void insertChild(Connection c, Barang b, int id) throws SQLException {
        if (b instanceof Cat) {
            Cat x = (Cat) b;
            exec(c, "INSERT INTO cat (barang_id, warna, volume_liter) VALUES (?, ?, ?)", id, x.getWarna(), x.getVolumeLiter());
        } else if (b instanceof Semen) {
            Semen x = (Semen) b;
            exec(c, "INSERT INTO semen (barang_id, berat_kg, tipe) VALUES (?, ?, ?)", id, x.getBeratKg(), x.getTipe());
        } else if (b instanceof Keramik) {
            Keramik x = (Keramik) b;
            exec(c, "INSERT INTO keramik (barang_id, ukuran, motif) VALUES (?, ?, ?)", id, x.getUkuran(), x.getMotif());
        } else if (b instanceof Pipa) {
            Pipa x = (Pipa) b;
            exec(c, "INSERT INTO pipa (barang_id, diameter, panjang_meter) VALUES (?, ?, ?)", id, x.getDiameter(), x.getPanjangMeter());
        } else if (b instanceof Perkakas) {
            exec(c, "INSERT INTO perkakas (barang_id, bahan) VALUES (?, ?)", id, ((Perkakas) b).getBahan());
            if (b instanceof Paku) exec(c, "INSERT INTO paku (barang_id, ukuran) VALUES (?, ?)", id, ((Paku) b).getUkuran());
            else if (b instanceof Palu) exec(c, "INSERT INTO palu (barang_id, berat_gram) VALUES (?, ?)", id, ((Palu) b).getBeratGram());
            else if (b instanceof Obeng) exec(c, "INSERT INTO obeng (barang_id, tipe_mata) VALUES (?, ?)", id, ((Obeng) b).getTipeMata());
        }
    }

    // ===== UPDATE =====
    public void update(Barang b, int tokoId) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                exec(conn, "UPDATE barang SET toko_id = ?, nama_barang = ?, merek = ?, satuan = ?, harga = ?, stok = ? WHERE id = ?",
                        tokoId, b.getNamaBarang(), b.getMerek(), b.getSatuan(), b.getHarga(), b.getStok(), b.getId());
                int id = b.getId();
                if (b instanceof Cat) {
                    Cat x = (Cat) b;
                    exec(conn, "UPDATE cat SET warna = ?, volume_liter = ? WHERE barang_id = ?", x.getWarna(), x.getVolumeLiter(), id);
                } else if (b instanceof Semen) {
                    Semen x = (Semen) b;
                    exec(conn, "UPDATE semen SET berat_kg = ?, tipe = ? WHERE barang_id = ?", x.getBeratKg(), x.getTipe(), id);
                } else if (b instanceof Keramik) {
                    Keramik x = (Keramik) b;
                    exec(conn, "UPDATE keramik SET ukuran = ?, motif = ? WHERE barang_id = ?", x.getUkuran(), x.getMotif(), id);
                } else if (b instanceof Pipa) {
                    Pipa x = (Pipa) b;
                    exec(conn, "UPDATE pipa SET diameter = ?, panjang_meter = ? WHERE barang_id = ?", x.getDiameter(), x.getPanjangMeter(), id);
                } else if (b instanceof Perkakas) {
                    exec(conn, "UPDATE perkakas SET bahan = ? WHERE barang_id = ?", ((Perkakas) b).getBahan(), id);
                    if (b instanceof Paku) exec(conn, "UPDATE paku SET ukuran = ? WHERE barang_id = ?", ((Paku) b).getUkuran(), id);
                    else if (b instanceof Palu) exec(conn, "UPDATE palu SET berat_gram = ? WHERE barang_id = ?", ((Palu) b).getBeratGram(), id);
                    else if (b instanceof Obeng) exec(conn, "UPDATE obeng SET tipe_mata = ? WHERE barang_id = ?", ((Obeng) b).getTipeMata(), id);
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw PostgreSQLConnection.friendly(e);
            }
        }
    }

    // ===== DELETE =====
    public void delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM detail_penjualan WHERE barang_id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) throw new SQLException("Barang ini sudah dipakai di penjualan, tidak bisa dihapus.");
                }
            }
            exec(conn, "DELETE FROM barang WHERE id = ?", id);   // tabel subclass ikut terhapus (ON DELETE CASCADE)
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }

    private static void exec(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }
}
