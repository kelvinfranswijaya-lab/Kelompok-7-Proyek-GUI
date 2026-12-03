package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Penjual;
import view.AlertHelper;
import view.MainApp;

/** Controller login_form.fxml. Login memakai Penjual.signIn() (interface Login). */
public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            Penjual penjual = new Penjual("", username, password);
            if (!penjual.signIn()) {
                errorLabel.setText("Username atau password salah.");
                passwordField.clear();
                return;
            }
            Session.currentPenjual = penjual;
            Stage stage = (Stage) usernameField.getScene().getWindow();
            MainApp.showDashboard(stage);
        } catch (IllegalStateException | IOException e) {
            errorLabel.setText("Gagal login: " + e.getMessage());
        }
    }

    /** Membuka form registrasi akun penjual baru (Penjual.signUp()). */
    @FXML
    private void handleRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/register_form.fxml"));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            Stage dialog = new Stage();
            dialog.initOwner(usernameField.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Daftar Akun Penjual");
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
            AlertHelper.error("Gagal membuka form registrasi: " + e.getMessage());
        }
    }
}
