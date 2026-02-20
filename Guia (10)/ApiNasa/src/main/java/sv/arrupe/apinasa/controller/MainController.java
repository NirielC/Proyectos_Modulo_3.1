package sv.arrupe.apinasa.controller;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import sv.arrupe.apinasa.model.ApodResponse;
import sv.arrupe.apinasa.service.NasaService;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainController {

    // =========================
    // CONTROLES DEL FXML
    // =========================

    @FXML private DatePicker datePicker;
    @FXML private Label lblTitulo;
    @FXML private Label lblFecha;
    @FXML private Label lblDescripcion;
    @FXML private ImageView imageView;
    @FXML private ProgressIndicator loading;

    private boolean dark = false;

    private static final String DARK_CSS = "/sv/arrupe/apinasa/style/dark-theme.css";

    @FXML
    private void toggleDarkMode() {
        Scene scene = datePicker.getScene();
        String css = getClass().getResource(DARK_CSS).toExternalForm();

        if (!dark) {
            if (!scene.getStylesheets().contains(css)) scene.getStylesheets().add(css);
            dark = true;
        } else {
            scene.getStylesheets().remove(css);
            dark = false;
        }
    }

    @FXML private ListView<String> listFavoritos;

    private final sv.arrupe.apinasa.dao.FavoritoDAO favoritoDAO = new sv.arrupe.apinasa.dao.FavoritoDAO();
    private ApodResponse ultimoApod = null;

    @FXML
    private void guardarFavorito() {
        if (ultimoApod == null || datePicker.getValue() == null) {
            alertError("Sin datos", "Primero busca una imagen.");
            return;
        }

        String fecha = datePicker.getValue().toString();
        favoritoDAO.guardar(fecha, ultimoApod.getTitle(), ultimoApod.getUrl());

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Favoritos");
        a.setHeaderText("Guardado");
        a.setContentText("Se guardó la fecha: " + fecha);
        a.showAndWait();

        cargarFavoritosEnLista();
    }

    private void cargarFavoritosEnLista() {
        if (listFavoritos == null) return;
        listFavoritos.getItems().setAll(favoritoDAO.listarFechas());
    }

    // =========================
    // SERVICIO (RED)
    // =========================
    private final NasaService nasaService = new NasaService();

    // =========================
    // REGLAS DE LA GUÍA
    // =========================

    // APOD no tiene datos antes de esta fecha:
    private static final LocalDate MIN_DATE = LocalDate.of(1995, 6, 16);

    // Formato solicitado: "12 de febrero de 2026"
    private final DateTimeFormatter fmtBonito =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));

    // =========================
    // CACHE SIMPLE (Map)
    // Key = "yyyy-MM-dd" (lo que manda el DatePicker.toString())
    // =========================
    private final Map<String, ApodResponse> cache = new HashMap<>();

    // =========================
    // INIT
    // =========================
    @FXML
    public void initialize() {
        // Poner fecha de hoy al iniciar
        datePicker.setValue(LocalDate.now());

        // Mostrar fecha en formato bonito
        mostrarFechaBonita(datePicker.getValue());

        // Asegurarnos de que el loading empiece oculto
        if (loading != null) loading.setVisible(false);

        // (Opcional) cada vez que cambie la fecha, actualiza el label bonito
        datePicker.valueProperty().addListener((obs, old, nueva) -> {
            if (nueva != null) mostrarFechaBonita(nueva);
        });

        cargarFavoritosEnLista();
    }

    // =========================
    // BOTÓN HOY
    // =========================
    @FXML
    private void hoy() {
        datePicker.setValue(LocalDate.now());
        buscarImagen(); // carga sin presionar “Buscar”
    }

    // =========================
    // ACCIÓN PRINCIPAL: BUSCAR
    // =========================
    @FXML
    private void buscarImagen() {

        // 1) Validar fecha
        LocalDate date = datePicker.getValue();
        if (!validarFechaMinima(date)) return;

        // 2) Mostrar fecha bonita en el label
        mostrarFechaBonita(date);

        // 3) Preparar el string de fecha que usa la API: yyyy-MM-dd
        String fecha = date.toString();

        // 4) Crear tarea en segundo plano (Task)
        //    IMPORTANTE: esto evita que la UI se congele mientras hace HTTP
        Task<ApodResponse> task = new Task<>() {
            @Override
            protected ApodResponse call() throws Exception {

                // 4.1) Si ya está en cache, NO hacemos HTTP
                if (cache.containsKey(fecha)) {
                    return cache.get(fecha);
                }

                // 4.2) Si no está en cache, llamamos al servicio (HTTP)
                ApodResponse apod = nasaService.getApod(fecha);

                // 4.3) Guardar en cache para futuras consultas
                cache.put(fecha, apod);

                return apod;
            }
        };

        // 5) Antes de iniciar el Task: mostrar loading y limpiar un poco la UI
        setLoading(true);
        lblTitulo.setText("Cargando...");
        lblDescripcion.setText("");
        imageView.setImage(null);

        // 6) Cuando el Task termina BIEN
        task.setOnSucceeded(e -> {
            setLoading(false);
            ApodResponse apod = task.getValue();
            mostrarApod(apod);
        });

        // 7) Cuando el Task termina MAL
        task.setOnFailed(e -> {
            setLoading(false);
            manejarError(task.getException());
        });

        // 8) Ejecutar el Task en un thread aparte
        new Thread(task).start();
    }

    // =========================
    // MOSTRAR DATOS EN LA UI
    // =========================
    private void mostrarApod(ApodResponse apod) {
        ultimoApod = apod;
        if (apod == null) {
            alertError("Respuesta vacía", "La API no devolvió datos.");
            return;
        }

        // Título + descripción
        lblTitulo.setText(apod.getTitle());
        lblDescripcion.setText(apod.getExplanation());

        String media = apod.getMedia_type() == null ? "" : apod.getMedia_type().toLowerCase();

        // Si es imagen, mostrar en ImageView
        if (media.equals("image")) {
            Image image = new Image(apod.getUrl(), true); // true = carga en background
            imageView.setImage(image);
            return;
        }

        // Si es video:
        if (media.equals("video")) {
            String urlVideo = apod.getUrl();

            lblDescripcion.setText(
                    "⚠ Este contenido es un VIDEO.\n" +
                            "Enlace: " + urlVideo + "\n\n" +
                            apod.getExplanation()
            );

            // Intentar abrirlo en el navegador (opcional)
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI.create(urlVideo));
                }
            } catch (Exception ex) {
                // Si no se puede abrir, no lo matamos, solo avisamos suave
                alertError("Video detectado", "No pude abrir el navegador, pero aquí está el enlace:\n" + urlVideo);
            }
            return;
        }

        // Si viene algo raro
        lblDescripcion.setText("Tipo de contenido desconocido: " + media + "\n\n" + apod.getExplanation());
    }

    // =========================
    // FORMATO FECHA BONITO
    // =========================
    private void mostrarFechaBonita(LocalDate date) {
        if (lblFecha != null && date != null) {
            lblFecha.setText(date.format(fmtBonito));
        }
    }

    // =========================
    // VALIDACIÓN FECHA MÍNIMA
    // =========================
    private boolean validarFechaMinima(LocalDate date) {
        if (date == null) {
            alertError("Fecha inválida", "Selecciona una fecha.");
            return false;
        }
        if (date.isBefore(MIN_DATE)) {
            alertError("Fecha inválida", "APOD no tiene datos antes del 16 de junio de 1995.");
            return false;
        }
        return true;
    }

    // =========================
    // LOADING ON/OFF
    // =========================
    private void setLoading(boolean isLoading) {
        if (loading != null) {
            loading.setVisible(isLoading);
        }
    }

    // =========================
    // ERRORES AMIGABLES
    // =========================
    private void manejarError(Throwable ex) {
        if (ex == null) {
            alertError("Error", "Ocurrió un error desconocido.");
            return;
        }

        String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();

        // Caso: límite de API (a veces el mensaje contiene 429)
        if (msg.contains("429")) {
            alertError("Límite de API (429)",
                    "La API te limitó por demasiadas solicitudes.\n" +
                            "Espera un rato o usa una API KEY propia.");
            return;
        }

        // Caso: sin conexión / timeout
        if (ex instanceof HttpTimeoutException || msg.toLowerCase().contains("timed out")) {
            alertError("Tiempo de espera",
                    "La solicitud tardó demasiado.\n" +
                            "Revisa tu internet e intenta de nuevo.");
            return;
        }

        if (msg.toLowerCase().contains("connect") || msg.toLowerCase().contains("network")) {
            alertError("Sin conexión",
                    "No se pudo conectar a internet.\n" +
                            "Revisa tu conexión e intenta de nuevo.");
            return;
        }

        // Default
        alertError("Error", "Ocurrió un problema:\n" + msg);
    }

    private void alertError(String titulo, String contenido) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(titulo);
        a.setContentText(contenido);
        a.showAndWait();
    }
}
