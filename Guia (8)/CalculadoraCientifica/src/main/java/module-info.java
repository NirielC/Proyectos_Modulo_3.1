module com.example.calculadoracientifica {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.calculadoracientifica to javafx.fxml;
    exports com.example.calculadoracientifica;
}