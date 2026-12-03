package controller;

import database.UserDAO;
import java.sql.SQLException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Pembeli;
import model.Penjual;
import model.User;
import view.AlertHelper;

/** CRUD User (abstract) dengan subclass Penjual dan Pembeli. */
public class UserTableController {
    @FXML private TextField namaField;
    @FXML private ComboBox<String> peranCombo;
    @FXML private VBox penjualBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button submitBtn;
    @FXML private Button updateBtn;
    @FXML private Button deleteBtn;

    @FXML private TableView<User> table;
    @FXML private TableColumn<User, Number> colId;
    @FXML private TableColumn<User, String> colNama;
    @FXML private TableColumn<User, String> colPeran;
    @FXML private TableColumn<User, String> colLainnya;

    private final UserDAO dao = new UserDAO();
    private final ObservableList<User> data = FXCollections.observableArrayList();
    private Runnable onSessionUpdated;

    public void setOnSessionUpdated(Runnable callback) {
        this.onSessionUpdated = callback;
    }

    @FXML
    private void initialize() {
        peranCombo.setItems(FXCollections.observableArrayList("Penjual", "Pembeli"));
        peranCombo.setValue("Penjual");
        peranCombo.valueProperty().addListener((obs, o, n) -> updatePeranFields());
        updatePeranFields();

        colId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getId()));
        colNama.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNama()));
        colPeran.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPeran()));
        colLainnya.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue() instanceof Penjual ? "Username: " + ((Penjual) cd.getValue()).getUsername() : "-"));
        table.setItems(data);

        submitBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNotNull());
        updateBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, u) -> {
            if (u != null) fillForm(u);
        });
        loadData();
    }

    public void refreshData() {
        loadData();
    }

    private void updatePeranFields() {
        boolean penjual = "Penjual".equals(peranCombo.getValue());
        penjualBox.setVisible(penjual);
        penjualBox.setManaged(penjual);
    }

    private void loadData() {
        try {
            data.setAll(dao.getUser());
        } catch (SQLException e) {
            AlertHelper.error("Gagal memuat data: " + e.getMessage());
        }
    }

    private void fillForm(User u) {
        namaField.setText(u.getNama());
        peranCombo.setValue(u.getPeran());
        peranCombo.setDisable(true);          // peran tidak boleh diubah saat edit
        if (u instanceof Penjual) {
            usernameField.setText(((Penjual) u).getUsername());
            passwordField.clear();            // hash tidak ditampilkan
        } else {
            usernameField.clear();
            passwordField.clear();
        }
    }

    @FXML
    private void handleClear() {
        namaField.clear();
        usernameField.clear();
        passwordField.clear();
        peranCombo.setDisable(false);
        table.getSelectionModel().clearSelection();
    }

    private User buildFromForm(int id) {
        String nama = namaField.getText().trim();
        if (nama.isEmpty()) {
            AlertHelper.error("Nama wajib diisi.");
            return null;
        }
        User u = "Penjual".equals(peranCombo.getValue())
                ? new Penjual(nama, usernameField.getText(), passwordField.getText())
                : new Pembeli(nama);
        u.setId(id);
        return u;
    }

    private boolean isValid(User u, boolean update) {
        if (!(u instanceof Penjual)) return true;
        Penjual p = (Penjual) u;
        if (!Penjual.usernameValid(p.getUsername())) {
            AlertHelper.error(Penjual.PESAN_USERNAME);
            return false;
        }
        boolean passwordKosong = p.getPassword().isEmpty();
        if (update && passwordKosong) return true;     // password tidak diganti
        if (!Penjual.passwordValid(p.getPassword())) {
            AlertHelper.error(Penjual.PESAN_PASSWORD);
            return false;
        }
        return true;
    }

    @FXML
    private void handleSubmit() {
        User u = buildFromForm(0);
        if (u == null || !isValid(u, false)) return;
        try {
            dao.insert(u);
            loadData();
            handleClear();
            AlertHelper.info("Data pengguna berhasil ditambahkan.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal menyimpan: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        User u = buildFromForm(selected.getId());
        if (u == null || !isValid(u, true)) return;
        if (!AlertHelper.confirm("Simpan perubahan untuk " + selected.getNama() + "?")) return;
        try {
            dao.update(u);
            if (u instanceof Penjual && Session.currentPenjual != null
                    && u.getId() == Session.currentPenjual.getId()) {
                Session.currentPenjual.setNama(u.getNama());
                Session.currentPenjual.setUsername(((Penjual) u).getUsername());
                if (onSessionUpdated != null) onSessionUpdated.run();
            }
            loadData();
            handleClear();
            AlertHelper.info("Data pengguna berhasil diperbarui.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal mengubah: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (Session.currentPenjual != null && selected.getId() == Session.currentPenjual.getId()) {
            AlertHelper.error("Akun yang sedang login tidak bisa dihapus.");
            return;
        }
        if (!AlertHelper.confirm("Hapus " + selected.getNama() + "?")) return;
        try {
            dao.delete(selected.getId());
            loadData();
            handleClear();
            AlertHelper.info("Data pengguna berhasil dihapus.");
        } catch (SQLException e) {
            AlertHelper.error("Gagal menghapus: " + e.getMessage());
        }
    }
}
