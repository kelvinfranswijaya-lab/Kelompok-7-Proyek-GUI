package model;

public class Palu extends Perkakas {
    private int beratGram;
    public Palu(String nama, String merek, double harga, String bahan, int beratGram) {
        super(nama, merek, "pcs", harga, bahan); setBeratGram(beratGram);
    }
    public Palu() { this("", "", 0, "", 0); }
    public int getBeratGram() { return beratGram; }
    public void setBeratGram(int v) { if (v < 0) throw new IllegalArgumentException("Berat tidak boleh negatif."); beratGram = v; }
    @Override public String getDetail() { return infoDasar() + ", bahan: " + getBahan() + ", berat: " + beratGram + " gram"; }
}
