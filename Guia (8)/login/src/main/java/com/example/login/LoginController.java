package com.example.login;

import javafx.scene.control.Alert;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;

    @FXML
    private void iniciarSesion() {
        String user = txtUsuario.getText();
        String pass = txtPassword.getText();

        if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            alerta("Campos vacíos", "Ingrese usuario y contraseña.");
            return;
        }

        String USER_OK = "admin";
        String PASS_OK = "1234";
        if (user.equals(USER_OK) && pass.equals(PASS_OK)) {
            abrirPerfil(user);
            Stage actual = (Stage) txtUsuario.getScene().getWindow();
            actual.close();
        } else {
            alerta("Credenciales incorrectas", "Usuario o contraseña incorrectos. Intente de nuevo.");
            txtPassword.clear();
            txtUsuario.requestFocus();
        }
    }

    private void abrirPerfil(String user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("perfil-view.fxml"));
            Scene scene = new Scene(loader.load(), 350, 200);

            // PASAR EL USUARIO AL PERFIL
            PerfilController controller = loader.getController();
            controller.setUsuario(user);

            Stage stage = new Stage();
            stage.setTitle("Perfil");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("No se pudo abrir la ventana de perfil.");
            alert.showAndWait();
        }

    }

    private void alerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
