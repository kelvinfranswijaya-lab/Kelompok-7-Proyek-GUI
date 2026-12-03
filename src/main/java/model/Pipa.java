package model;

public class Pipa extends Barang {
    private String diameter;
    private double panjangMeter;
    public Pipa(String nama, String merek, double harga, String diameter, double panjangMeter) {
        super(nama, merek, "batang", harga); setDiameter(diameter); setPanjangMeter(panjangMeter);
    }
    public Pipa() { this("", "", 0, "", 0); }
    public String getDiameter() { return diameter; }
    public void setDiameter(String v) { diameter = v == null ? "" : v.trim(); }
    public double getPanjangMeter() { return panjangMeter; }
    public void setPanjangMeter(double v) { if (v < 0) throw new IllegalArgumentException("Panjang tidak boleh negatif."); panjangMeter = v; }
    @Override public String getKategori() { return "Pipa"; }
    @Override public String getDetail() { return infoDasar() + ", diameter: " + diameter + ", panjang: " + panjangMeter + " m"; }
}
