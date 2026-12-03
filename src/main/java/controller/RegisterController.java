package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Penjual;
import view.AlertHelper;

/** Controller register_form.fxml: registrasi lewat Penjual.signUp(). */
public class RegisterController {
    @FXML private TextField namaField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField ulangiField;
    @FXML private Label errorLabel;

    @FXML
    private void handleDaftar() {
        if (!passwordField.getText().equals(ulangiField.getText())) {
            errorLabel.setText("Konfirmasi password tidak sama.");
            return;
        }
        try {
            new Penjual(namaField.getText(), usernameField.getText(), passwordField.getText()).signUp();
            AlertHelper.info("Akun berhasil dibuat. Silakan login.");
            handleBatal();
        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleBatal() {
        ((Stage) namaField.getScene().getWindow()).close();
    }
}
