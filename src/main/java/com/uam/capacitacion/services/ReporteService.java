package com.uam.capacitacion.services;

import com.uam.capacitacion.dao.ConexionBD;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Genera los dos reportes de JasperReports: carga el .jrxml desde resources, lo compila
 * (una sola vez por ejecución), lo llena con una conexión JDBC, lo exporta a PDF y lo
 * muestra en JasperViewer.
 */
public class ReporteService {

    public static final String PARAM_CODIGO_CURSO = "P_CODIGO_CURSO";

    private static final String REPORTE_GENERAL = "reporte_general_matriculas.jrxml";
    private static final String REPORTE_POR_CURSO = "reporte_matriculas_por_curso.jrxml";
    private static final String CARPETA_REPORTES = "/com/uam/capacitacion/reports/";
    private static final Path CARPETA_PDF = Path.of("reportes-generados");

    private static final Map<String, JasperReport> COMPILADOS = new ConcurrentHashMap<>();

    /** Reporte 1: todas las matrículas, sin parámetros. */
    public JasperPrint generarReporteGeneral() throws SQLException, JRException {
        return llenar(REPORTE_GENERAL, new HashMap<>());
    }

    /** Reporte 2: solo las matrículas del curso; el código viaja como String en P_CODIGO_CURSO. */
    public JasperPrint generarReportePorCurso(String codigoCurso) throws SQLException, JRException {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put(PARAM_CODIGO_CURSO, codigoCurso);
        return llenar(REPORTE_POR_CURSO, parametros);
    }

    /** Guarda el reporte como PDF en reportes-generados/ y devuelve la ruta. */
    public Path exportarPdf(JasperPrint impreso, String nombreBase) throws JRException, IOException {
        Files.createDirectories(CARPETA_PDF);
        String marca = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path destino = CARPETA_PDF.resolve(nombreBase + "_" + marca + ".pdf");
        JasperExportManager.exportReportToPdfFile(impreso, destino.toString());
        return destino.toAbsolutePath();
    }

    /**
     * Abre el visor de JasperReports. Es Swing, así que se abre en el hilo de Swing.
     * El false hace que cerrar el visor no cierre la aplicación.
     */
    public void mostrar(JasperPrint impreso, String titulo) {
        SwingUtilities.invokeLater(() -> {
            JasperViewer visor = new JasperViewer(impreso, false);
            visor.setTitle(titulo);
            visor.setVisible(true);
        });
    }

    private JasperPrint llenar(String archivo, Map<String, Object> parametros) throws SQLException, JRException {
        JasperReport reporte = compilar(archivo);
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return JasperFillManager.fillReport(reporte, parametros, conexion);
        }
    }

    private JasperReport compilar(String archivo) throws JRException {
        JasperReport compilado = COMPILADOS.get(archivo);
        if (compilado != null) {
            return compilado;
        }
        try (InputStream jrxml = ReporteService.class.getResourceAsStream(CARPETA_REPORTES + archivo)) {
            if (jrxml == null) {
                throw new JRException("No se encontró el diseño del reporte: " + archivo);
            }
            compilado = JasperCompileManager.compileReport(jrxml);
            COMPILADOS.put(archivo, compilado);
            return compilado;
        } catch (IOException e) {
            throw new JRException("No se pudo leer " + archivo, e);
        }
    }
}
