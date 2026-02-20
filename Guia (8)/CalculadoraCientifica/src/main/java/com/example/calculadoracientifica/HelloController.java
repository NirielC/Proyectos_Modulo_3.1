package com.example.calculadoracientifica;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.ArrayList;
import java.util.List;


public class HelloController {

    @FXML
    private TextField txtNumero;

    @FXML
    private ListView<Double> lvNumeros;

    @FXML
    private ComboBox<String> cbOperacion;

    @FXML
    private Label lblResultado;

    @FXML
    public void initialize() {
        cbOperacion.getItems().addAll(
                "SUMA (Σ)",
                "PROMEDIO",
                "MAX",
                "MIN",
                "PRODUCTO",
                "POTENCIA",
                "RAÍZ",
                "LOG10",
                "CUADRADO"
        );
    }

    @FXML
    private void agregarNumero() {
        String texto = txtNumero.getText();

        if (texto == null || texto.trim().isEmpty()) {
            lblResultado.setText("Escribe un número primero.");
            return;
        }

        try {
            double n = Double.parseDouble(texto.trim());
            numeros.add(n);
            lvNumeros.getItems().add(n);
            txtNumero.clear();
            lblResultado.setText("Número agregado: " + n);
        } catch (NumberFormatException ex) {
            lblResultado.setText("Eso no es un número válido.");
        }
    }

    @FXML
    private void calcular() {
        String op = cbOperacion.getValue();

        if (op == null) {
            lblResultado.setText("Seleccione una operación.");
            return;
        }

        if (numeros.isEmpty()) {
            lblResultado.setText("Agregue números primero.");
            return;
        }

        double resultado = 0;

        switch (op) {
            case "SUMA (Σ)":
                resultado = numeros.stream().mapToDouble(Double::doubleValue).sum();
                break;

            case "PROMEDIO":
                resultado = numeros.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                break;

            case "MAX":
                resultado = numeros.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                break;

            case "MIN":
                resultado = numeros.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                break;

            case "PRODUCTO":
                resultado = 1;
                for (double n : numeros) {
                    resultado *= n;
                }
                break;

            case "POTENCIA":
                if (numeros.size() < 2) {
                    lblResultado.setText("Se necesitan al menos 2 números.");
                    return;
                }
                resultado = Math.pow(numeros.get(0), numeros.get(1));
                break;

            case "RAÍZ":
                resultado = Math.sqrt(numeros.getFirst());
                break;

            case "LOG10":
                resultado = Math.log10(numeros.getFirst());
                break;

            case "CUADRADO":
                resultado = Math.pow(numeros.getFirst(), 2);
                break;
        }
        lblResultado.setText("Resultado: " + resultado);

        numeros.clear();
        lvNumeros.getItems().clear();
    }

    private final List<Double> numeros = new ArrayList<>();

}
