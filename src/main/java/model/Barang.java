package model;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Kelas induk (abstract) seluruh barang toko bangunan sesuai UML. */
public abstract class Barang {
    private int id;
    private String namaBarang;
    private String merek;
    private String satuan;
    private double harga;
    private int stok;

    public Barang(String namaBarang, String merek, String satuan, double harga) {
        setNamaBarang(namaBarang); setMerek(merek); setSatuan(satuan); setHarga(harga);
    }
    public Barang() { this("", "", "", 0); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String v) { namaBarang = v == null ? "" : v.trim(); }
    public String getMerek() { return merek; }
    public void setMerek(String v) { merek = v == null ? "" : v.trim(); }
    public String getSatuan() { return satuan; }
    public void setSatuan(String v) { satuan = v == null ? "" : v.trim(); }
    public double getHarga() { return harga; }
    public void setHarga(double v) {
        if (v < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");
        harga = v;
    }

    public int getStok() { return stok; }
    public void setStok(int v) {
        if (v < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        stok = v;
    }

    /** Abstract: diisi oleh tiap jenis barang. */
    public abstract String getKategori();
    /** Abstract: diisi oleh tiap jenis barang. */
    public abstract String getDetail();

    /** Dipakai ComboBox di form penjualan. */
    @Override public String toString() { return namaBarang + " - " + merek + "  (" + formatRupiah(harga) + ")  | stok: " + stok; }

    public String tampilInfo() {
        String per = satuan.isEmpty() ? "" : "/" + satuan;
        return getKategori() + " | " + getDetail() + " | " + formatRupiah(harga) + per + " | stok: " + stok;
    }

    /** Bagian awal detail yang sama untuk semua barang: "nama - merek". */
    protected String infoDasar() { return namaBarang + " - " + merek; }

    /** 185000 -> "185.000" (tidak bergantung locale komputer). */
    public static String formatAngka(double nilai) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", s).format(nilai);
    }
    public static String formatRupiah(double nilai) { return "Rp" + formatAngka(nilai); }
}
