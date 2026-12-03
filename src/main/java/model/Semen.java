package model;

public class Semen extends Barang {
    private double beratKg;
    private String tipe;
    public Semen(String nama, String merek, double harga, double beratKg, String tipe) {
        super(nama, merek, "sak", harga); setBeratKg(beratKg); setTipe(tipe);
    }
    public Semen() { this("", "", 0, 0, ""); }
    public double getBeratKg() { return beratKg; }
    public void setBeratKg(double v) { if (v < 0) throw new IllegalArgumentException("Berat tidak boleh negatif."); beratKg = v; }
    public String getTipe() { return tipe; }
    public void setTipe(String v) { tipe = v == null ? "" : v.trim(); }
    @Override public String getKategori() { return "Semen"; }
    @Override public String getDetail() { return infoDasar() + ", berat: " + beratKg + " kg, tipe: " + tipe; }
}
