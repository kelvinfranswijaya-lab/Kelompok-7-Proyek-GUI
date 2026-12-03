package model;

/** Kelas abstract untuk perkakas (Paku, Palu, Obeng) sesuai UML. */
public abstract class Perkakas extends Barang {
    private String bahan;
    public Perkakas(String namaBarang, String merek, String satuan, double harga, String bahan) {
        super(namaBarang, merek, satuan, harga); setBahan(bahan);
    }
    public Perkakas() { this("", "", "pcs", 0, ""); }
    public String getBahan() { return bahan; }
    public void setBahan(String v) { bahan = v == null ? "" : v.trim(); }
    @Override public String getKategori() { return "Perkakas"; }
    @Override public abstract String getDetail();
}
