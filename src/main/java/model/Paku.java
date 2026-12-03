package model;

public class Paku extends Perkakas {
    private String ukuran;
    public Paku(String nama, String merek, double harga, String bahan, String ukuran) {
        super(nama, merek, "box", harga, bahan); setUkuran(ukuran);
    }
    public Paku() { this("", "", 0, "", ""); }
    public String getUkuran() { return ukuran; }
    public void setUkuran(String v) { ukuran = v == null ? "" : v.trim(); }
    @Override public String getDetail() { return infoDasar() + ", bahan: " + getBahan() + ", ukuran: " + ukuran; }
}
