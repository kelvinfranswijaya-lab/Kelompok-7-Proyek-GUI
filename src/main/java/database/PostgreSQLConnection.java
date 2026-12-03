package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgreSQLConnection {
    // Sesuaikan dengan PostgreSQL di komputer masing-masing
    private static final String URL = "jdbc:postgresql://localhost:5432/TokoBangunann";
    private static final String USER = "postgres";
    private static final String PASSWORD = "kelvin123";

    public static Connection getConnection() throws SQLException {
        // Daftarkan driver secara eksplisit agar aman pada proyek no-build tools
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC PostgreSQL (postgresql-42.7.14.jar) belum ada di folder lib/.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Mengecek status koneksi ke database PostgreSQL untuk ditampilkan di UI. */
    public static String checkStatus() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                return "Status Database: Terhubung ke PostgreSQL (toko_bangunan)";
            }
            return "Status Database: Tidak terhubung";
        } catch (SQLException e) {
            return "Status Database: Gagal terhubung - " + friendly(e).getMessage();
        }
    }

    /** Ubah error PostgreSQL umum menjadi pesan yang mudah dibaca pengguna. */
    public static SQLException friendly(SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return new SQLException("Data duplikat: nilai yang harus unik (mis. username atau no. nota) sudah dipakai.",
                    state, e);
        }
        if ("23503".equals(state)) {
            return new SQLException("Data masih dipakai oleh data lain, tidak bisa dihapus.",
                    state, e);
        }
        if ("22001".equals(state)) {
            return new SQLException("Teks yang dimasukkan terlalu panjang melebihi batas kolom database.",
                    state, e);
        }
        if ("23514".equals(state)) {
            return new SQLException("Nilai input tidak memenuhi aturan validasi database.",
                    state, e);
        }
        if ("08001".equals(state) || "08006".equals(state)) {
            return new SQLException("Tidak dapat terhubung ke server PostgreSQL. Pastikan layanan PostgreSQL aktif.",
                    state, e);
        }
        return e;
    }
}
