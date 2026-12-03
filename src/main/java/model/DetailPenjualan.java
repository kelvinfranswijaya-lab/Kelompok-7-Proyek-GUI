package model;

/** Satu baris barang dalam penjualan (composition dari Penjualan, association ke Barang). */
public class DetailPenjualan {
    private int id;
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;

    public DetailPenjualan(Barang barang, int jumlah) {
        setBarang(barang);
        setJumlah(jumlah);
        setHargaSatuan(barang.getHarga());
    }

    public DetailPenjualan(Barang barang, int jumlah, double hargaSatuan) {
        setBarang(barang);
        setJumlah(jumlah);
        setHargaSatuan(hargaSatuan);
    }

    public DetailPenjualan() {
        this.jumlah = 1;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Barang getBarang() { return barang; }
    public void setBarang(Barang v) {
        if (v == null) throw new IllegalArgumentException("Barang tidak boleh null.");
        barang = v;
        if (hargaSatuan == 0) hargaSatuan = v.getHarga();
    }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int v) {
        if (v < 1 || v > Penjualan.MAX_JUMLAH) {
            throw new IllegalArgumentException("Jumlah harus antara 1 sampai " + Penjualan.MAX_JUMLAH + ".");
        }
        jumlah = v;
    }

    public double getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(double v) {
        if (v < 0) throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        hargaSatuan = v;
    }

    public double hitungSubtotal() {
        return hargaSatuan * jumlah;
    }
}
