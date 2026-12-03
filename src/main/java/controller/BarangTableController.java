package controller;

import database.BarangDAO;
import database.TokoDAO;
import java.sql.SQLException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Barang;
import model.Cat;
import model.Keramik;
import model.Obeng;
import model.Paku;
import model.Palu;
import model.Pipa;
import model.Semen;
import model.Toko;
import view.AlertHelper;

/**
 * CRUD Barang (abstract) beserta 7 subclass-nya untuk toko utama.
 * Dua kolom "atribut khusus" berubah label sesuai jenis yang dipilih (polymorphism).
 */
public class BarangTableController {
    private static final String[] JENIS = {"Cat", "Semen", "Keramik", "Pipa", "Paku", "Palu", "Obeng"};
    private static final String[][] LABEL = {
        {"Warna", "Volume (liter)"}, {"Berat (kg)", "Tipe"}, {"Ukuran", "Motif"}, {"Diameter", "Panjang (meter)"},
        {"Bahan", "Ukuran"}, {"Bahan", "Berat (gram)"}, {"Bahan", "Tipe mata"}};
    private static final String[] SATUAN = {"kaleng", "sak", "dus", "batang", "box", "pcs", "pcs"};

    @FXML private ComboBox<String> jenisCombo;
    @FXML private TextField namaField;
    @FXML private TextField merekField;
    @FXML private TextField satuanField;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;
    @FXML private Label label1;
    @FXML private Label label2;
    @FXML private TextField field1;
    @FXML private TextField field2;
    @FXML private Button submitBtn;
    @FXML private Button updateBtn;
    @FXML private Button deleteBtn;

    @FXML private TableView<Barang> table;
    @FXML private TableColumn<Barang, Number> colId;
    @FXML private TableColumn<Barang, String> colJenis;
    @FXML private TableColumn<Barang, String> colNama;
    @FXML private TableColumn<Barang, String> colMerek;
    @FXML private TableColumn<Barang, String> colHarga;
    @FXML private TableColumn<Barang, Number> colStok;
    @FXML private TableColumn<Barang, String> colSatuan;
    @FXML private TableColumn<Barang, String> colDetail;

    private final BarangDAO dao = new BarangDAO();
    private final TokoDAO tokoDAO = new TokoDAO();
    private final ObservableList<Barang> data = FXCollections.observableArrayList();
    private Toko tokoAktif;

    @FXML
    private void initialize() {
        jenisCombo.setItems(FXCollections.observableArrayList(JENIS));
        jenisCombo.valueProperty().addListener((obs, o, n) -> updateJenisFields(true));
        jenisCombo.setValue("Cat");

        colId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getId()));
        colJenis.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getClass().getSimpleName()));
        colNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNamaBarang()));
        colMerek.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getMerek()));
        colHarga.setCellValueFactory(cd -> new SimpleStringProperty(Barang.formatRupiah(cd.getValue().getHarga())));
        colStok.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getStok()));
        colSatuan.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getSatuan()));
        colDetail.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDetail()));
        table.setItems(data);

        submitBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNotNull());
        updateBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, b) -> {
            if (b != null) fillForm(b);
        });
        refreshData();
    }

    /** Dipanggil saat tab dibuka kembali atau tombol Muat Ulang diklik agar stok selalu sinkron. */
    public void refreshData() {
        loadTokoAktif();
        loadData();
    }

    @FXML
    private void handleRefresh() {
        refreshData();
    }

    private void loadTokoAktif() {
        try {
            tokoAktif = tokoDAO.getDefaultToko();
        } catch (SQLException e) {
            AlertHelper.error("Gagal memuat data toko: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            data.setAll(dao.getAll());
        } catch (SQLException e) {
            AlertHelper.error("Gagal memuat data: " + e.getMessage());
        }
    }

    private int indexJenis() { return jenisCombo.getSelectionModel().getSelectedIndex(); }

    private void updateJenisFields(boolean isiSatuan) {
        int i = indexJenis();
        if (i < 0) return;
        label1.setText(LABEL[i][0] + ":");
        label2.setText(LABEL[i][1] + ":");
        if (isiSatuan && table.getSelectionModel().getSelectedItem() == null) satuanField.setText(SATUAN[i]);
    }

    private static String angka(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    private void fillForm(Barang b) {
        jenisCombo.setValue(b.getClass().getSimpleName());
        jenisCombo.setDisable(true);         // jenis tidak boleh diubah saat edit
        namaField.setText(b.getNamaBarang());
        merekField.setText(b.getMerek());
        satuanField.setText(b.getSatuan());
        hargaField.setText(angka(b.getHarga()));
        stokField.setText(String.valueOf(b.getStok()));
        updateJenisFields(false);
        if (b instanceof Cat) { field1.setText(((Cat) b).getWarna()); field2.setText(angka(((Cat) b).getVolumeLiter())); }
        else if (b instanceof Semen) { field1.setText(angka(((Semen) b).getBeratKg())); field2.setText(((Semen) b).getTipe()); }
        else if (b instanceof Keramik) { field1.setText(((Keramik) b).getUkuran()); field2.setText(((Keramik) b).getMotif()); }
        else if (b instanceof Pipa) { field1.setText(((Pipa) b).getDiameter()); field2.setText(angka(((Pipa) b).getPanjangMeter())); }
        else if (b instanceof Paku) { field1.setText(((Paku) b).getBahan()); field2.setText(((Paku) b).getUkuran()); }
        else if (b instanceof Palu) { field1.setText(((Palu) b).getBahan()); field2.setText(String.valueOf(((Palu) b).getBeratGram())); }
        else if (b instanceof Obeng) { field1.setText(((Obeng) b).getBahan()); field2.setText(((Obeng) b).getTipeMata()); }
    }

    @FXML
    private void handleClear() {
        namaField.clear();
        merekField.clear();
        hargaField.clear();
        stokField.clear();
        field1.clear();
        field2.clear();
        jenisCombo.setDisable(false);
        table.getSelectionModel().clearSelection();
        updateJenisFields(true);
    }

    /** Membuat objek Barang sesuai jenis; null (dengan pesan error) jika isian tidak valid. */
    private Barang buildFromForm(int id) {
        String nama = namaField.getText().trim();
        String merek = merekField.getText().trim();
        String satuan = satuanField.getText().trim();
        String f1 = field1.getText().trim();
        String f2 = field2.getText().trim();
        if (tokoAktif == null) {
            loadTokoAktif();
            if (tokoAktif == null) return null;
        }
        if (nama.isEmpty() || merek.isEmpty() || satuan.isEmpty() || f1.isEmpty() || f2.isEmpty()) {
            AlertHelper.error("Semua isian wajib diisi.");
            return null;
        }
        try {
            double harga = Double.parseDouble(hargaField.getText().trim().replace(',', '.'));
            int stok = Integer.parseInt(stokField.getText().trim());
            Barang b;
            switch (jenisCombo.getValue()) {
                case "Cat":     b = new Cat(nama, merek, harga, f1, Double.parseDouble(f2.replace(',', '.'))); break;
                case "Semen":   b = new Semen(nama, merek, harga, Double.parseDouble(f1.replace(',', '.')), f2); break;
                case "Keramik": b = new Keramik(nama, merek, harga, f1, f2); break;
                case "Pipa":    b = new Pipa(nama, merek, harga, f1, Double.parseDouble(f2.replace(',', '.'))); break;
                case "Paku":    b = new Paku(nama, merek, harga, f1, f2); break;
                case "Palu":    b = new Palu(nama, merek, harga, f1, Integer.parseInt(f2)); break;
                default:        b = new Obeng(nama, merek, harga, f1, f2); break;
            }
            b.setSatuan(satuan);
            b.setStok(stok);
            b.setId(id);
            return b;
        } catch (NumberFormatException e) {
            AlertHelper.error("Harga, stok, dan atribut bertanda angka harus diisi angka yang valid.");
        } catch (IllegalArgumentException e) {
            AlertHelper.error(e.getMessage());
        }
        return null;
    }

    @FXML
    private void handleSubmit() {
        Barang b = buildFromForm(0);
        if (b == null) return;
        try {
            dao.insert(b, tokoAktif.getId());
            loadData();
            handleClear();
            AlertHelper.info("Barang berhasil ditambahkan.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal menyimpan: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Barang selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Barang b = buildFromForm(selected.getId());
        if (b == null) return;
        if (!AlertHelper.confirm("Simpan perubahan untuk " + selected.getNamaBarang() + "?")) return;
        try {
            dao.update(b, tokoAktif.getId());
            loadData();
            handleClear();
            AlertHelper.info("Barang berhasil diperbarui.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal mengubah: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Barang selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Hapus " + selected.getNamaBarang() + "?")) return;
        try {
            dao.delete(selected.getId());
            loadData();
            handleClear();
            AlertHelper.info("Barang berhasil dihapus.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal menghapus: " + e.getMessage());
        }
    }
}
