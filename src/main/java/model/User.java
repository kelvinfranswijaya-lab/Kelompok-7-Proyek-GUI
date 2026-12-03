package model;

/** Kelas abstract pengguna sesuai class diagram. Ditambah id sebagai primary key tabel users. */
public abstract class User {
    private int id;
    private String nama;

    public User(String nama) { setNama(nama); }
    public User() { this(""); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String v) { nama = v == null ? "" : v.trim(); }

    public abstract String getPeran();

    /** Dipakai ComboBox. */
    @Override public String toString() { return nama; }
}
