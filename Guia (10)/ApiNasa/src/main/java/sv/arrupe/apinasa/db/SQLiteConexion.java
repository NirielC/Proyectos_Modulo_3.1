package sv.arrupe.apinasa.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class SQLiteConexion {

    private static final String URL = "jdbc:sqlite:favoritos.db";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
