package sv.arrupe.tienda;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/sv/arrupe/tienda/view/tienda.fxml"));
                Scene scene = new Scene(fxmlLoader.load(), 600, 500);
        stage.setTitle("Tienda con JavaFX + JDBC");
        scene.getStylesheets().add(getClass().getResource("/sv/arrupe/tienda/styles/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
