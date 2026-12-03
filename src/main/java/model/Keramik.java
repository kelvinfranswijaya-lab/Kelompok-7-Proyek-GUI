package model;

public class Keramik extends Barang {
    private String ukuran;
    private String motif;
    public Keramik(String nama, String merek, double harga, String ukuran, String motif) {
        super(nama, merek, "dus", harga); setUkuran(ukuran); setMotif(motif);
    }
    public Keramik() { this("", "", 0, "", ""); }
    public String getUkuran() { return ukuran; }
    public void setUkuran(String v) { ukuran = v == null ? "" : v.trim(); }
    public String getMotif() { return motif; }
    public void setMotif(String v) { motif = v == null ? "" : v.trim(); }
    @Override public String getKategori() { return "Keramik"; }
    @Override public String getDetail() { return infoDasar() + ", ukuran: " + ukuran + ", motif: " + motif; }
}
