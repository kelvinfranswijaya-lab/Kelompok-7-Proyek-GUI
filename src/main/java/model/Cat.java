package model;

public class Cat extends Barang {
    private String warna;
    private double volumeLiter;
    public Cat(String nama, String merek, double harga, String warna, double volumeLiter) {
        super(nama, merek, "kaleng", harga); setWarna(warna); setVolumeLiter(volumeLiter);
    }
    public Cat() { this("", "", 0, "", 0); }
    public String getWarna() { return warna; }
    public void setWarna(String v) { warna = v == null ? "" : v.trim(); }
    public double getVolumeLiter() { return volumeLiter; }
    public void setVolumeLiter(double v) { if (v < 0) throw new IllegalArgumentException("Volume tidak boleh negatif."); volumeLiter = v; }
    @Override public String getKategori() { return "Cat"; }
    @Override public String getDetail() { return infoDasar() + ", warna: " + warna + ", volume: " + volumeLiter + " L"; }
}
