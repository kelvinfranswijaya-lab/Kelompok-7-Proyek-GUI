package controller;

import database.BarangDAO;
import database.PenjualanDAO;
import database.TokoDAO;
import database.UserDAO;
import java.sql.SQLException;
import java.time.LocalDateTime;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Barang;
import model.DetailPenjualan;
import model.Pembeli;
import model.Penjual;
import model.Penjualan;
import model.Toko;
import view.AlertHelper;

/**
 * Penjualan = association Penjual, Pembeli, Toko (single-store) dan DetailPenjualan (1..*).
 * Keranjang adalah sebuah Penjualan yang belum disimpan (draft).
 */
public class PenjualanTableController {
    @FXML private ComboBox<Penjual> penjualCombo;
    @FXML private ComboBox<Pembeli> pembeliCombo;
    @FXML private ComboBox<Barang> barangCombo;
    @FXML private TextField qtyField;

    @FXML private TableView<DetailPenjualan> cartTable;
    @FXML private TableColumn<DetailPenjualan, String> colCartNama;
    @FXML private TableColumn<DetailPenjualan, String> colCartHarga;
    @FXML private TableColumn<DetailPenjualan, Number> colCartQty;
    @FXML private TableColumn<DetailPenjualan, String> colCartSubtotal;
    @FXML private Label totalLabel;

    @FXML private Label historyLabel;
    @FXML private TableView<Penjualan> historyTable;
    @FXML private TableColumn<Penjualan, Number> colNoTrx;
    @FXML private TableColumn<Penjualan, String> colNoNota;
    @FXML private TableColumn<Penjualan, String> colTanggal;
    @FXML private TableColumn<Penjualan, String> colPenjual;
    @FXML private TableColumn<Penjualan, String> colPembeli;
    @FXML private TableColumn<Penjualan, Number> colJumlah;
    @FXML private TableColumn<Penjualan, String> colTotal;

    @FXML private TableView<DetailPenjualan> detailTable;
    @FXML private TableColumn<DetailPenjualan, String> colDetNama;
    @FXML private TableColumn<DetailPenjualan, String> colDetHarga;
    @FXML private TableColumn<DetailPenjualan, Number> colDetQty;
    @FXML private TableColumn<DetailPenjualan, String> colDetSubtotal;

    private final UserDAO userDAO = new UserDAO();
    private final TokoDAO tokoDAO = new TokoDAO();
    private final BarangDAO barangDAO = new BarangDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private Toko tokoAktif;
    private Penjualan draft = new Penjualan();
    private final ObservableList<DetailPenjualan> cart = FXCollections.observableArrayList();
    private final ObservableList<Penjualan> history = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCartNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getBarang().getNamaBarang()));
        colCartHarga.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().getHargaSatuan())));
        colCartQty.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getJumlah()));
        colCartSubtotal.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().hitungSubtotal())));
        cartTable.setItems(cart);

        colNoTrx.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getNomorTransaksi()));
        colNoNota.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNoNota()));
        colTanggal.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getTanggalWaktu()));
        colPenjual.setCellValueFactory(cd -> new SimpleStringProperty(nama(cd.getValue().getPenjual())));
        colPembeli.setCellValueFactory(cd -> new SimpleStringProperty(nama(cd.getValue().getPembeli())));
        colJumlah.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().hitungTotalJumlah()));
        colTotal.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().hitungTotal())));
        historyTable.setItems(history);

        colDetNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getBarang().getNamaBarang()));
        colDetHarga.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().getHargaSatuan())));
        colDetQty.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getJumlah()));
        colDetSubtotal.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().hitungSubtotal())));
        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, o, p) ->
                detailTable.setItems(p == null ? FXCollections.observableArrayList()
                                               : FXCollections.observableArrayList(p.getListDetail())));

        refreshData();
    }

    private static String nama(model.User u) { return u == null ? "-" : u.getNama(); }

    public void refreshData() {
        loadMaster();
        loadHistory();
    }

    /** Muat ulang toko utama, penjual, pembeli, dan seluruh barang toko. */
    private void loadMaster() {
        try {
            int penjualId = penjualCombo.getValue() != null ? penjualCombo.getValue().getId()
                    : (Session.currentPenjual != null ? Session.currentPenjual.getId() : -1);
            int pembeliId = pembeliCombo.getValue() != null ? pembeliCombo.getValue().getId() : -1;

            tokoAktif = tokoDAO.getDefaultToko();
            penjualCombo.setItems(FXCollections.observableArrayList(userDAO.getPenjual()));
            pembeliCombo.setItems(FXCollections.observableArrayList(userDAO.getPembeli()));
            barangCombo.setItems(FXCollections.observableArrayList(barangDAO.getAll()));

            penjualCombo.setValue(null);
            pembeliCombo.setValue(null);
            barangCombo.setValue(null);

            for (Penjual p : penjualCombo.getItems()) if (p.getId() == penjualId) { penjualCombo.setValue(p); break; }
            for (Pembeli b : pembeliCombo.getItems()) if (b.getId() == pembeliId) { pembeliCombo.setValue(b); break; }
        } catch (SQLException e) {
            AlertHelper.error("Gagal memuat data master: " + e.getMessage());
        }
    }

    private void loadHistory() {
        try {
            history.setAll(penjualanDAO.getAll());
            historyLabel.setText("Riwayat Penjualan (" + Penjualan.hitungTransaksiTersimpan() + " transaksi)");
        } catch (SQLException | IllegalStateException e) {
            AlertHelper.error("Gagal memuat riwayat penjualan: " + e.getMessage());
        }
    }

    private void refreshCart() {
        cart.setAll(draft.getListDetail());
        totalLabel.setText(draft.hitungTotalJumlah() + " item  |  Total: " + Barang.formatRupiah(draft.hitungTotal()));
    }

    @FXML
    private void handleRefresh() {
        refreshData();
    }

    @FXML
    private void handleAddItem() {
        Barang b = barangCombo.getValue();
        if (b == null) {
            AlertHelper.error("Pilih barang terlebih dahulu.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException e) {
            AlertHelper.error("Jumlah harus berupa bilangan bulat yang valid (1 - " + Penjualan.MAX_JUMLAH + ").");
            return;
        }
        if (qty <= 0 || qty > Penjualan.MAX_JUMLAH) {
            AlertHelper.error("Jumlah harus antara 1 sampai " + Penjualan.MAX_JUMLAH + ".");
            return;
        }
        int sudah = 0;
        for (DetailPenjualan d : draft.getListDetail()) if (d.getBarang().getId() == b.getId()) sudah = d.getJumlah();
        long totalQty = (long) sudah + qty;
        if (totalQty > Penjualan.MAX_JUMLAH) {
            AlertHelper.error("Total jumlah per barang di keranjang maksimal " + Penjualan.MAX_JUMLAH + ".");
            return;
        }
        if (totalQty > b.getStok()) {
            AlertHelper.error("Stok tidak cukup. Stok tersedia: " + b.getStok() + " " + b.getSatuan()
                    + ", sudah di keranjang: " + sudah);
            return;
        }
        try {
            draft.addDetail(b, qty);
            qtyField.setText("1");
            refreshCart();
        } catch (IllegalArgumentException e) {
            AlertHelper.error(e.getMessage());
        }
    }

    @FXML
    private void handleRemoveItem() {
        DetailPenjualan selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            draft.getListDetail().remove(selected);
            refreshCart();
        }
    }

    @FXML
    private void handleSave() {
        if (tokoAktif == null) {
            loadMaster();
            if (tokoAktif == null) return;
        }
        if (penjualCombo.getValue() == null || pembeliCombo.getValue() == null) {
            AlertHelper.error("Penjual dan pembeli wajib dipilih.");
            return;
        }
        if (draft.getListDetail().isEmpty()) {
            AlertHelper.error("Keranjang masih kosong.");
            return;
        }
        draft.setToko(tokoAktif);
        draft.setPenjual(penjualCombo.getValue());
        draft.setPembeli(pembeliCombo.getValue());
        draft.setTanggalWaktu(Penjualan.formatTanggal(LocalDateTime.now()));
        try {
            draft.simpanNota();
        } catch (IllegalStateException | IllegalArgumentException e) {
            AlertHelper.error("Gagal menyimpan penjualan: " + e.getMessage());
            loadMaster();       // stok mungkin berubah
            return;
        }
        Penjualan tersimpan = draft;
        draft = new Penjualan();
        refreshCart();
        pembeliCombo.setValue(null);
        loadMaster();           // stok barang berubah
        loadHistory();
        if (AlertHelper.confirm("Nota " + tersimpan.getNoNota() + " (transaksi ke-" + tersimpan.getNomorTransaksi()
                + ", " + tersimpan.hitungTotalJumlah() + " item) tersimpan.\nTampilkan nota?")) {
            tersimpan.cetakNota();
        }
    }

    @FXML
    private void handleInvoice() {
        Penjualan selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.error("Pilih penjualan di tabel riwayat.");
            return;
        }
        selected.cetakNota();
    }

    @FXML
    private void handleDeleteSale() {
        Penjualan selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.error("Pilih penjualan di tabel riwayat.");
            return;
        }
        if (!AlertHelper.confirm("Hapus nota " + selected.getNoNota() + "? Stok barang akan dikembalikan.")) return;
        try {
            penjualanDAO.delete(selected);
            detailTable.setItems(FXCollections.observableArrayList());
            loadMaster();
            loadHistory();
            AlertHelper.info("Penjualan berhasil dihapus dan stok dikembalikan.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal menghapus penjualan: " + e.getMessage());
        }
    }
}
