package model;

import database.PenjualanDAO;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import view.AlertHelper;

/**
 * Penjualan = association Penjual (1), Pembeli (1), Toko (1) dan DetailPenjualan (1..*, composition).
 * Satu Penjualan = satu nota. Nota ditampilkan sebagai invoice (WebView) lewat cetakNota().
 */
public class Penjualan {
    public static final int MAX_JUMLAH = 9999;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int id;
    private int nomorTransaksi;
    private String noNota;
    private String tanggalWaktu;
    private Penjual penjual;
    private Pembeli pembeli;
    private Toko toko;
    private final ArrayList<DetailPenjualan> listDetail = new ArrayList<>();

    public Penjualan(String noNota, String tanggalWaktu, Penjual penjual, Pembeli pembeli, Toko toko) {
        setNoNota(noNota); setTanggalWaktu(tanggalWaktu); setPenjual(penjual); setPembeli(pembeli); setToko(toko);
    }
    public Penjualan() { this("", formatTanggal(LocalDateTime.now()), null, null, null); }

    public static String formatTanggal(LocalDateTime t) { return t.format(FORMAT); }
    public static LocalDateTime parseTanggal(String s) { return LocalDateTime.parse(s, FORMAT); }

    /** Jumlah penjualan yang sudah tersimpan di database. */
    public static int hitungTransaksiTersimpan() {
        try {
            return new PenjualanDAO().count();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghitung transaksi: " + e.getMessage(), e);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNomorTransaksi() { return nomorTransaksi; }
    public void setNomorTransaksi(int v) { nomorTransaksi = v; }

    /** Tambah barang; barang yang sama digabung jumlahnya dengan proteksi batas maksimal. */
    public void addDetail(Barang barang, int jumlah) {
        if (barang == null) throw new IllegalArgumentException("Barang tidak boleh null.");
        if (jumlah < 1 || jumlah > MAX_JUMLAH) {
            throw new IllegalArgumentException("Jumlah harus antara 1 sampai " + MAX_JUMLAH + ".");
        }
        for (DetailPenjualan d : listDetail) {
            if (d.getBarang().getId() == barang.getId() && barang.getId() != 0) {
                long total = (long) d.getJumlah() + jumlah;
                if (total > MAX_JUMLAH) {
                    throw new IllegalArgumentException("Total jumlah per barang maksimal " + MAX_JUMLAH + ".");
                }
                d.setJumlah((int) total);
                return;
            }
        }
        listDetail.add(new DetailPenjualan(barang, jumlah));
    }

    public ArrayList<DetailPenjualan> getListDetail() { return listDetail; }
    public String getNoNota() { return noNota; }
    public void setNoNota(String v) { noNota = v == null ? "" : v.trim(); }
    public String getTanggalWaktu() { return tanggalWaktu; }
    public void setTanggalWaktu(String v) { tanggalWaktu = v == null ? "" : v.trim(); }
    public Penjual getPenjual() { return penjual; }
    public void setPenjual(Penjual v) { penjual = v; }
    public Pembeli getPembeli() { return pembeli; }
    public void setPembeli(Pembeli v) { pembeli = v; }
    public Toko getToko() { return toko; }
    public void setToko(Toko v) { toko = v; }

    public double hitungTotal() {
        double total = 0;
        for (DetailPenjualan d : listDetail) total += d.hitungSubtotal();
        return total;
    }

    /** Total kuantitas seluruh barang di nota (mis. 2 cat + 3 semen = 5). */
    public int hitungTotalJumlah() {
        int total = 0;
        for (DetailPenjualan d : listDetail) total += d.getJumlah();
        return total;
    }

    /** Menyimpan penjualan + detailnya ke database dan mengurangi stok (satu transaksi). */
    public void simpanNota() {
        if (penjual == null || pembeli == null || toko == null) throw new IllegalStateException("Penjual, pembeli, dan toko wajib dipilih.");
        if (listDetail.isEmpty()) throw new IllegalStateException("Nota belum berisi barang.");
        try {
            new PenjualanDAO().insert(this);
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /** Menampilkan nota/invoice di jendela WebView dengan tombol Cetak (butuh modul javafx.web). */
    public void cetakNota() {
        String html;
        try (InputStream in = Penjualan.class.getResourceAsStream("/Invoice.html")) {
            if (in == null) {
                AlertHelper.error("File template /Invoice.html tidak ditemukan di resources.");
                return;
            }
            html = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            AlertHelper.error("Template Invoice.html tidak bisa dibaca: " + e.getMessage());
            return;
        }
        StringBuilder rows = new StringBuilder();
        int no = 1;
        for (DetailPenjualan d : listDetail) {
            Barang b = d.getBarang();
            rows.append("<tr><td class=\"c\">").append(no++).append("</td>")
                .append("<td>").append(esc(b.getNamaBarang()))
                .append("<br><small>").append(esc(b.getMerek())).append(" | ").append(esc(b.getKategori()))
                .append("</small></td>")
                .append("<td class=\"r\">").append(Barang.formatRupiah(d.getHargaSatuan())).append("</td>")
                .append("<td class=\"c\">").append(d.getJumlah()).append(" ").append(esc(b.getSatuan())).append("</td>")
                .append("<td class=\"r\">").append(Barang.formatRupiah(d.hitungSubtotal())).append("</td></tr>");
        }
        html = html.replace("{{NO_NOTA}}", esc(noNota))
                   .replace("{{NO_TRX}}", String.valueOf(nomorTransaksi))
                   .replace("{{TANGGAL}}", esc(tanggalWaktu))
                   .replace("{{TOKO}}", esc(toko == null ? "Toko Bangunan" : toko.getNamaToko()))
                   .replace("{{ALAMAT}}", esc(toko == null ? "" : toko.getAlamatToko() + " | Telp. " + toko.getTelpToko()))
                   .replace("{{PENJUAL}}", esc(penjual == null ? "-" : penjual.getNama()))
                   .replace("{{PEMBELI}}", esc(pembeli == null ? "-" : pembeli.getNama()))
                   .replace("{{ROWS}}", rows.toString())
                   .replace("{{TOTAL_ITEM}}", hitungTotalJumlah() + " item")
                   .replace("{{TOTAL}}", Barang.formatRupiah(hitungTotal()));

        WebView web = new WebView();
        web.getEngine().loadContent(html);
        Stage stage = new Stage();
        Button btnCetak = new Button("Cetak");
        btnCetak.setOnAction(ev -> {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(stage)) {
                web.getEngine().print(job);
                job.endJob();
            }
        });
        HBox bar = new HBox(10, btnCetak);
        bar.setPadding(new Insets(10));
        BorderPane root = new BorderPane(web);
        root.setBottom(bar);
        stage.setTitle("Nota " + noNota);
        stage.setScene(new Scene(root, 760, 800));
        stage.show();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
