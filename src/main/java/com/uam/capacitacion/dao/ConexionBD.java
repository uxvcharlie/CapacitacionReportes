package com.uam.capacitacion.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexiones JDBC a bdcapacitacion.
 *
 * Las credenciales no están en el código ni en el repositorio. Se leen, en este orden:
 *   1. variables de entorno DB_URL, DB_USER y DB_PASSWORD;
 *   2. el archivo db.properties en la carpeta del proyecto (está en .gitignore;
 *      se crea copiando db.properties.example).
 * Si faltan la URL o el usuario se usan la base local y el usuario postgres.
 */
public final class ConexionBD {

    private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/bdcapacitacion";
    private static final Properties CONFIG = cargarConfiguracion();

    static {
        DriverManager.setLoginTimeout(5);   // si la base no responde, avisar en 5 s y no dejar la app esperando
    }

    private ConexionBD() {
    }

    /** Quien la pide la cierra (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(
                valor("DB_URL", "db.url", URL_POR_DEFECTO),
                valor("DB_USER", "db.user", "postgres"),
                valor("DB_PASSWORD", "db.password", ""));
    }

    private static String valor(String variableEntorno, String clave, String porDefecto) {
        String delEntorno = System.getenv(variableEntorno);
        if (delEntorno != null && !delEntorno.isBlank()) {
            return delEntorno;
        }
        return CONFIG.getProperty(clave, porDefecto);
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        Path archivo = Path.of(System.getProperty("db.config", "db.properties"));
        if (Files.isRegularFile(archivo)) {
            try (InputStream entrada = Files.newInputStream(archivo)) {
                propiedades.load(entrada);
            } catch (IOException e) {
                System.err.println("No se pudo leer " + archivo.toAbsolutePath() + ": " + e.getMessage());
            }
        }
        return propiedades;
    }
}
