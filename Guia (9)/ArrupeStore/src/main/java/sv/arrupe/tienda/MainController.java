package sv.arrupe.tienda;

import sv.arrupe.tienda.dao.ProductoDAO;
import sv.arrupe.tienda.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Optional;

public class MainController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;

    // BUSQUEDA
    @FXML private TextField txtBuscar;

    @FXML private TableView<Producto> tablaProcuctos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    // TOTALES
    @FXML private Label lblTotalProductos;
    @FXML private Label lblValorInventario;

    private ProductoDAO dao = new ProductoDAO();
    private Producto productoSeleccionado = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colNombre.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colPrecio.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(data.getValue().getPrecio()).asObject());
        colStock.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getStock()).asObject());

        // Selección de fila -> carga datos en los TextField
        tablaProcuctos.getSelectionModel().selectedItemProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null) {
                productoSeleccionado = nuevo;
                txtNombre.setText(nuevo.getNombre());
                txtPrecio.setText(String.valueOf(nuevo.getPrecio()));
                txtStock.setText(String.valueOf(nuevo.getStock()));
            }
        });

        cargarDatos();
        actualizarTotales();
    }

    private void cargarDatos() {
        ObservableList<Producto> lista = FXCollections.observableArrayList(dao.listar());
        tablaProcuctos.setItems(lista);
    }

    // =========================
    // VALIDACIONES + ALERT
    // =========================
    private boolean validarCampos() {
        String nombre = txtNombre.getText().trim();
        String precioTxt = txtPrecio.getText().trim();
        String stockTxt = txtStock.getText().trim();

        if (nombre.isEmpty() || precioTxt.isEmpty() || stockTxt.isEmpty()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Campos vacíos", "Completa nombre, precio y stock.");
            return false;
        }

        try {
            Double.parseDouble(precioTxt);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Precio inválido", "El precio debe ser numérico.");
            return false;
        }

        int stock;
        try {
            stock = Integer.parseInt(stockTxt);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Stock inválido", "El stock debe ser entero.");
            return false;
        }

        if (stock <= 0) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Stock inválido", "El stock debe ser entero positivo.");
            return false;
        }

        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String header, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(header);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    // =========================
    // LIMPIAR
    // =========================
    @FXML
    private void limpiarCampos() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        if (txtBuscar != null) txtBuscar.clear();

        tablaProcuctos.getSelectionModel().clearSelection();
        productoSeleccionado = null;
    }

    // =========================
    // INSERT
    // =========================
    @FXML
    private void agregarProducto() {
        if (!validarCampos()) return;

        Producto p = new Producto(
                txtNombre.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim()),
                Integer.parseInt(txtStock.getText().trim())
        );

        dao.insertar(p);
        cargarDatos();
        actualizarTotales();
        limpiarCampos(); // <- requisito
    }

    // =========================
    // DELETE con confirmación
    // =========================
    @FXML
    private void eliminarProducto() {
        Producto seleccionado = tablaProcuctos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Sin selección", "Selecciona un producto para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Seguro que quieres eliminar?");
        confirm.setContentText("Producto: " + seleccionado.getNombre());

        Optional<ButtonType> r = confirm.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.OK) {
            dao.eliminar(seleccionado.getId());
            cargarDatos();
            actualizarTotales();
            limpiarCampos();
        }
    }

    // =========================
    // UPDATE (Editar)
    // =========================
    @FXML
    private void actualizarProducto() {
        if (productoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Sin selección", "Selecciona un producto para actualizar.");
            return;
        }

        if (!validarCampos()) return;

        productoSeleccionado.setNombre(txtNombre.getText().trim());
        productoSeleccionado.setPrecio(Double.parseDouble(txtPrecio.getText().trim()));
        productoSeleccionado.setStock(Integer.parseInt(txtStock.getText().trim()));

        dao.actualizar(productoSeleccionado); // <- debes crearlo en tu DAO
        cargarDatos();
        actualizarTotales();
        limpiarCampos();
    }

    // =========================
    // BUSCAR por nombre (LIKE)
    // =========================
    @FXML
    private void buscarPorNombre() {
        String q = txtBuscar.getText().trim();
        ObservableList<Producto> lista = FXCollections.observableArrayList(dao.buscarPorNombre(q)); // <- crear en DAO
        tablaProcuctos.setItems(lista);
    }

    // =========================
    // TOTALES
    // =========================
    private void actualizarTotales() {
        if (lblTotalProductos == null || lblValorInventario == null) return;

        int total = dao.totalProductos();      // <- crear en DAO
        double valor = dao.valorInventario();  // <- crear en DAO

        lblTotalProductos.setText("Total productos: " + total);
        lblValorInventario.setText("Valor inventario: " + String.format("%.2f", valor));
    }
}
