package view;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        showLogin(stage);
    }

    public static void showLogin(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(MainApp.class.getResource("/login_form.fxml"));
        Scene scene = new Scene(root);
        applyStyle(scene);
        stage.setTitle("Penjual Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    public static void showDashboard(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(MainApp.class.getResource("/main_window.fxml"));
        Scene scene = new Scene(root);
        applyStyle(scene);
        stage.setTitle("Toko Bangunan");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    private static void applyStyle(Scene scene) {
        scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
