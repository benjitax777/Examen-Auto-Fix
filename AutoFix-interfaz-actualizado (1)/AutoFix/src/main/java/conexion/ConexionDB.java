package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
public class ConexionDB {


    public static Connection conectar() throws SQLException {
        try {
            Path carpeta = Paths.get(System.getenv("LOCALAPPDATA"), "AutoFix");
            Files.createDirectories(carpeta);

            return DriverManager.getConnection(
                    "jdbc:sqlite:" + carpeta.resolve("autofix.db")
            );

        } catch (java.io.IOException e) {
            throw new SQLException("No se pudo crear la carpeta de AutoFix", e);
        }

    }

    public static void crearTabla(){
        String sql = "CREATE TABLE IF NOT EXISTS vehiculos (" +
                "patente TEXT PRIMARY KEY," +
                "marca TEXT NOT NULL, " +
                "modelo TEXT NOT NULL, " +
                "anio INTEGER NOT NULL, " +
                "tipo TEXT NOT NULL, " +
                "numero_puertas INTEGER, " +
                "capacidad_carga REAL, " +
                "cantidad_asientos INTEGER" +
                ")";

        try (Connection conexion = conectar();
             Statement statement = conexion.createStatement()) {
            statement.execute(sql);
        } catch ( SQLException e){
            System.out.println("Error al crear tabla : " + e.getMessage());
        }
    }
}
