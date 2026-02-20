package com.example.formularioingreso;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.Period;

import javafx.scene.Scene;

import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import javafx.geometry.Insets;

import javafx.stage.Stage;

import javafx.scene.Node;

import javafx.event.ActionEvent;



public class HelloController {

    @FXML
    private TextField txtNombre;

    @FXML
    private DatePicker dpNacimiento;

    @FXML
    private ComboBox<String> cbBachillerato;

    @FXML
    private Label lblResultado;

    @FXML
    public void initialize() {
        cbBachillerato.getItems().addAll(
                "General",
                "Contador",
                "Electrónica",
                "Desarrollo de Software"
        );
    }

    @FXML
    private void procesarFormulario() {

        String nombre = txtNombre.getText();
        LocalDate nacimiento = dpNacimiento.getValue();
        String bachillerato = cbBachillerato.getValue();

        if (nombre == null || nombre.trim().isEmpty() || nacimiento == null || bachillerato == null) {
            lblResultado.setText("Complete todos los campos");
            return;
        }

        int edad = Period.between(nacimiento, LocalDate.now()).getYears();

        String mensaje =
                "Bienvenido " + nombre + "\n" +
                        "Tu edad es: " + edad + " años\n" +
                        "Estudiante del bachillerato en: " + bachillerato;

        // Crear controles de la nueva ventana
        Label lbl = new Label(mensaje);
        lbl.setWrapText(true);

        Stage ventanaResultado = new Stage();   // ← primero creamos la ventana

        Button btnCerrar = new Button("Cerrar");   // ← botón cerrar
        btnCerrar.setOnAction(e -> ventanaResultado.close());  // ← acción cerrar

        VBox root = new VBox(lbl, btnCerrar);   // ← agregamos label y botón
        root.setPadding(new Insets(15));
        root.setSpacing(10);

        ventanaResultado.setTitle("Resultado del formulario");
        ventanaResultado.setScene(new Scene(root, 350, 180));
        ventanaResultado.show();
    }

    @FXML
    private void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
