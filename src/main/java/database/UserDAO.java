package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pembeli;
import model.Penjual;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

/** DAO untuk User (abstract) beserta subclass Penjual dan Pembeli: tabel users, penjual, pembeli. */
public class UserDAO {
    private static final int BCRYPT_ROUNDS = 12;   // work factor = 2^12

    private static final String BASE_SELECT =
        "SELECT u.id, u.nama, u.peran, p.username, p.password "
        + "FROM users u LEFT JOIN penjual p ON p.penjual_id = u.id ";

    private User map(ResultSet rs) throws SQLException {
        User u;
        if ("Penjual".equals(rs.getString("peran"))) {
            u = new Penjual(rs.getString("nama"), rs.getString("username"), rs.getString("password"));
        } else {
            u = new Pembeli(rs.getString("nama"));
        }
        u.setId(rs.getInt("id"));
        return u;
    }

    // ===== READ =====
    public List<User> getUser() throws SQLException { return query("ORDER BY u.id"); }

    public List<Penjual> getPenjual() throws SQLException {
        List<Penjual> list = new ArrayList<>();
        for (User u : query("WHERE u.peran = 'Penjual' ORDER BY u.nama")) list.add((Penjual) u);
        return list;
    }

    public List<Pembeli> getPembeli() throws SQLException {
        List<Pembeli> list = new ArrayList<>();
        for (User u : query("WHERE u.peran = 'Pembeli' ORDER BY u.nama")) list.add((Pembeli) u);
        return list;
    }

    private List<User> query(String tail) throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SELECT + tail);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return list;
    }

    // ===== LOGIN (BCrypt.checkpw) =====
    /** @return Penjual jika username & password cocok, selain itu null. */
    public Penjual login(String username, String password) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SELECT + "WHERE p.username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = map(rs);
                    if (u instanceof Penjual) {
                        Penjual p = (Penjual) u;
                        try {
                            if (BCrypt.checkpw(password, p.getPassword())) return p;
                        } catch (IllegalArgumentException ex) {
                            return null;     // isi kolom password bukan hash BCrypt yang valid
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
        return null;
    }

    // ===== CREATE =====
    public void insert(User u) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO users (nama, peran) VALUES (?, ?) RETURNING id")) {
                    ps.setString(1, u.getNama());
                    ps.setString(2, u.getPeran());
                    try (ResultSet rs = ps.executeQuery()) { rs.next(); id = rs.getInt(1); }
                }
                if (u instanceof Penjual) {
                    Penjual p = (Penjual) u;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO penjual (penjual_id, username, password) VALUES (?, ?, ?)")) {
                        ps.setInt(1, id);
                        ps.setString(2, p.getUsername());
                        ps.setString(3, BCrypt.hashpw(p.getPassword(), BCrypt.gensalt(BCRYPT_ROUNDS)));
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO pembeli (pembeli_id) VALUES (?)")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                u.setId(id);
            } catch (SQLException e) {
                conn.rollback();
                throw PostgreSQLConnection.friendly(e);
            }
        }
    }

    // ===== UPDATE =====
    public void update(User u) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET nama = ? WHERE id = ?")) {
                    ps.setString(1, u.getNama());
                    ps.setInt(2, u.getId());
                    ps.executeUpdate();
                }
                if (u instanceof Penjual) {
                    Penjual p = (Penjual) u;
                    boolean passwordBaru = !p.getPassword().isEmpty();
                    String sql = passwordBaru
                            ? "UPDATE penjual SET username = ?, password = ? WHERE penjual_id = ?"
                            : "UPDATE penjual SET username = ? WHERE penjual_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, p.getUsername());
                        if (passwordBaru) {
                            ps.setString(2, BCrypt.hashpw(p.getPassword(), BCrypt.gensalt(BCRYPT_ROUNDS)));
                            ps.setInt(3, p.getId());
                        } else {
                            ps.setInt(2, p.getId());
                        }
                        ps.executeUpdate();
                    }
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
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM penjualan WHERE penjual_id = ? OR pembeli_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) throw new SQLException("Data ini sudah dipakai di penjualan, tidak bisa dihapus.");
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();   // penjual / pembeli ikut terhapus (ON DELETE CASCADE)
            }
        } catch (SQLException e) {
            throw PostgreSQLConnection.friendly(e);
        }
    }
}
