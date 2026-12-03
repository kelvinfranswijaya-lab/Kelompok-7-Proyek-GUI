package controller;

import database.PostgreSQLConnection;
import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import view.AlertHelper;
import view.MainApp;

/** Controller main_window.fxml: sidebar + TabPane dengan auto-refresh antar tab dan status DB. */
public class DashboardController {
    @FXML private TabPane tabPane;
    @FXML private Label greetingLabel;
    @FXML private Label lblStatus;

    private boolean openingNewTab;

    @FXML
    private void initialize() {
        updateGreeting();
        lblStatus.setText("Status Database: Mengecek koneksi...");
        new Thread(() -> {
            String status = PostgreSQLConnection.checkStatus();
            Platform.runLater(() -> lblStatus.setText(status));
        }, "db-status-check").start();

        // Otomatis menyegarkan data saat pengguna berpindah ke tab yang sudah terbuka
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (!openingNewTab && newTab != null) {
                refreshTab(newTab);
            }
        });

        openTab("Penjualan", "/penjualan_table.fxml");
    }

    private void updateGreeting() {
        String nama = (Session.currentPenjual != null) ? Session.currentPenjual.getNama() : "Guest";
        greetingLabel.setText("Hi, " + nama);
    }

    @FXML private void openUser()      { openTab("Kelola Pengguna", "/user_table.fxml"); }
    @FXML private void openBarang()    { openTab("Kelola Barang", "/barang_table.fxml"); }
    @FXML private void openPenjualan() { openTab("Penjualan", "/penjualan_table.fxml"); }

    @FXML
    private void handleLogout() {
        Session.currentPenjual = null;
        Stage stage = (Stage) tabPane.getScene().getWindow();
        try {
            MainApp.showLogin(stage);
        } catch (IOException e) {
            AlertHelper.error("Gagal membuka form login: " + e.getMessage());
        }
    }

    private void openTab(String title, String fxml) {
        for (Tab t : tabPane.getTabs()) {
            if (title.equals(t.getText())) {
                if (tabPane.getSelectionModel().getSelectedItem() == t) {
                    refreshTab(t);
                } else {
                    tabPane.getSelectionModel().select(t);
                }
                return;
            }
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent content = loader.load();
            Object controller = loader.getController();
            if (controller instanceof UserTableController) {
                ((UserTableController) controller).setOnSessionUpdated(this::updateGreeting);
            }
            Tab tab = new Tab(title, content);
            tab.setUserData(controller);
            openingNewTab = true;
            try {
                tabPane.getTabs().add(tab);
                tabPane.getSelectionModel().select(tab);
            } finally {
                openingNewTab = false;
            }
        } catch (IOException e) {
            AlertHelper.error("Gagal membuka " + title + ": " + e.getMessage());
        }
    }

    private void refreshTab(Tab tab) {
        Object ctrl = tab.getUserData();
        if (ctrl instanceof PenjualanTableController) ((PenjualanTableController) ctrl).refreshData();
        else if (ctrl instanceof BarangTableController) ((BarangTableController) ctrl).refreshData();
        else if (ctrl instanceof UserTableController) ((UserTableController) ctrl).refreshData();
    }
}
