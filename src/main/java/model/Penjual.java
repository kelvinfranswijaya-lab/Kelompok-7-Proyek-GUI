package model;

import database.UserDAO;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Penjual (kasir) extends User dan implements Login. Data akun disimpan di PostgreSQL (password di-hash BCrypt). */
public class Penjual extends User implements Login {
    // Pola email RFC 5322 yang disederhanakan
    private static final Pattern EMAIL = Pattern.compile(
        "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+(?:\\.[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+)*"
        + "@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$");
    // 8-20 karakter, minimal 1 angka, 1 huruf kecil, 1 huruf besar, 1 karakter spesial, tanpa spasi
    private static final Pattern PASSWORD = Pattern.compile(
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()+=-])(?=\\S+$).{8,20}$");

    public static final String PESAN_USERNAME = "Username harus berupa alamat email yang valid.";
    public static final String PESAN_PASSWORD =
        "Password 8-20 karakter, minimal 1 angka, 1 huruf kecil, 1 huruf besar, "
        + "1 karakter spesial (!@#$%^&*()+=-), dan tanpa spasi.";

    private String username;
    private String password;

    public Penjual(String nama, String username, String password) {
        super(nama);
        setUsername(username);
        setPassword(password);
    }
    public Penjual() { this("", "", ""); }

    public String getUsername() { return username; }
    public void setUsername(String v) { username = v == null ? "" : v.trim(); }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v == null ? "" : v; }

    @Override public String getPeran() { return "Penjual"; }

    /** Username harus berupa alamat email yang valid. */
    public static boolean usernameValid(String s) { return s != null && EMAIL.matcher(s).matches(); }
    /** Password 8-20 karakter: angka, huruf kecil, huruf besar, karakter spesial, tanpa spasi. */
    public static boolean passwordValid(String s) { return s != null && PASSWORD.matcher(s).matches(); }

    /** Registrasi akun baru: validasi lalu simpan ke tabel users + penjual. */
    @Override
    public void signUp() {
        if (getNama().isEmpty()) throw new IllegalArgumentException("Nama wajib diisi.");
        if (!usernameValid(username)) throw new IllegalArgumentException(PESAN_USERNAME);
        if (!passwordValid(password)) throw new IllegalArgumentException(PESAN_PASSWORD);
        try {
            new UserDAO().insert(this);
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /** Login: cocokkan username + password (BCrypt.checkpw). Jika berhasil id dan nama terisi dari database. */
    @Override
    public boolean signIn() {
        try {
            Penjual p = new UserDAO().login(username, password);
            if (p == null) return false;
            setId(p.getId());
            setNama(p.getNama());
            setPassword("");            // password asli tidak disimpan di memori
            return true;
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}
