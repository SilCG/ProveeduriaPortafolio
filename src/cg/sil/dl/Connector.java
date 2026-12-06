package cg.sil.dl;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class Connector {

    private Connector() {
    }

    public static Connection getConnection() throws SQLException {
        String archivo = System.getProperty("proveeduria.db.config", "DB.properties");
        Properties propiedades = new Properties();

        try (BufferedReader lector = Files.newBufferedReader(Path.of(archivo), StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el archivo de configuración " + archivo, e);
        }

        return DBAccess.abrirConexion(propiedades);
    }
}