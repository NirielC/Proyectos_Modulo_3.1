package sv.arrupe.apinasa.dao;

import sv.arrupe.apinasa.db.SQLiteConexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoritoDAO {

    public FavoritoDAO() {
        crearTablaSiNoExiste();
    }

    private void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS favoritos(
                fecha TEXT PRIMARY KEY,
                titulo TEXT,
                url TEXT
            )
            """;

        try (Connection conn = SQLiteConexion.getConnection();
             Statement st = conn.createStatement()) {

            st.execute(sql);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void guardar(String fecha, String titulo, String url) {
        String sql = "INSERT OR REPLACE INTO favoritos(fecha, titulo, url) VALUES (?, ?, ?)";

        try (Connection conn = SQLiteConexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fecha);
            ps.setString(2, titulo);
            ps.setString(3, url);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<String> listarFechas() {
        List<String> fechas = new ArrayList<>();
        String sql = "SELECT fecha FROM favoritos ORDER BY fecha DESC";

        try (Connection conn = SQLiteConexion.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) fechas.add(rs.getString("fecha"));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return fechas;
    }
}
