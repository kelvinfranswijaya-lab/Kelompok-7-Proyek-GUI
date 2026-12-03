package model;

import database.BarangDAO;
import java.sql.SQLException;
import java.util.ArrayList;

/** Toko menyimpan katalog Barang (aggregation 1 ke 0..*). Katalog dimuat dari tabel barang. */
public class Toko {
    private int id;
    private String namaToko;
    private String alamatToko;
    private String telpToko;
    private final ArrayList<Barang> katalog = new ArrayList<>();
    private boolean katalogTerisi;

    public Toko(String namaToko, String alamatToko, String telpToko) {
        setNamaToko(namaToko); setAlamatToko(alamatToko); setTelpToko(telpToko);
    }
    public Toko() { this("", "", ""); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    /** Memuat barang milik toko ini dari database (sekali saja; muatUlangKatalog() untuk memuat lagi). */
    private void isiKatalog() {
        if (katalogTerisi) return;
        try {
            katalog.clear();
            katalog.addAll(new BarangDAO().getByToko(id));
            katalogTerisi = true;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memuat katalog: " + e.getMessage(), e);
        }
    }
    public void muatUlangKatalog() { katalogTerisi = false; }

    /** Menyimpan barang baru ke database sebagai milik toko ini dan menyinkronkan katalog. */
    public void tambahBarang(Barang barang) {
        if (barang == null) throw new IllegalArgumentException("Barang tidak boleh null.");
        try {
            new BarangDAO().insert(barang, id);
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        muatUlangKatalog();
        isiKatalog();
    }

    public Barang getBarang(int index) {
        isiKatalog();
        if (index < 0 || index >= katalog.size()) throw new IndexOutOfBoundsException("Nomor barang tidak ada.");
        return katalog.get(index);
    }

    public void tampilkanKatalog() {
        isiKatalog();
        for (int i = 0; i < katalog.size(); i++) System.out.println((i + 1) + ". " + katalog.get(i).tampilInfo());
    }

    public String getNamaToko() { return namaToko; }
    public void setNamaToko(String v) { namaToko = v == null ? "" : v.trim(); }
    public String getAlamatToko() { return alamatToko; }
    public void setAlamatToko(String v) { alamatToko = v == null ? "" : v.trim(); }
    public String getTelpToko() { return telpToko; }
    public void setTelpToko(String v) { telpToko = v == null ? "" : v.trim(); }
    public ArrayList<Barang> getKatalog() { isiKatalog(); return katalog; }

    /** Dipakai ComboBox. */
    @Override public String toString() { return namaToko; }
}
