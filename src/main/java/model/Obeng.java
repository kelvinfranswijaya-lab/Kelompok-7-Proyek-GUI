package model;

public class Obeng extends Perkakas {
    private String tipeMata;
    public Obeng(String nama, String merek, double harga, String bahan, String tipeMata) {
        super(nama, merek, "pcs", harga, bahan); setTipeMata(tipeMata);
    }
    public Obeng() { this("", "", 0, "", ""); }
    public String getTipeMata() { return tipeMata; }
    public void setTipeMata(String v) { tipeMata = v == null ? "" : v.trim(); }
    @Override public String getDetail() { return infoDasar() + ", bahan: " + getBahan() + ", tipe mata: " + tipeMata; }
}
