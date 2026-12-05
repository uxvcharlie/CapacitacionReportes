package com.uam.capacitacion.controllers;

import com.uam.capacitacion.dao.CursoDAO;
import com.uam.capacitacion.models.Curso;
import com.uam.capacitacion.services.CursoNoValidoException;
import com.uam.capacitacion.services.ReporteService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

import java.nio.file.Path;
import java.sql.SQLException;

/**
 * Controller de reportes-matriculas.fxml.
 * La consulta a la base y la generación del reporte corren en un Task (fuera del hilo de
 * JavaFX) para que la ventana no se congele; los Alert se muestran de vuelta en el hilo de JavaFX.
 */
public class ReportesMatriculasController {

    /** Mismo largo que la columna academico.cursos.codigo, VARCHAR(15). */
    static final int LARGO_MAXIMO_CODIGO = 15;

    @FXML private TextField txtCodigoCurso;
    @FXML private Button btnReporteGeneral;
    @FXML private Button btnReportePorCurso;
    @FXML private Label lblEstado;

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ReporteService reporteService = new ReporteService();

    /** Reporte 1. No lee el TextField: funciona escriba lo que escriba el usuario. */
    @FXML
    private void generarReporteGeneral() {
        ejecutar(new Task<>() {
            @Override
            protected Resultado call() throws Exception {
                JasperPrint impreso = reporteService.generarReporteGeneral();
                Path pdf = reporteService.exportarPdf(impreso, "reporte_general_matriculas");
                return new Resultado(impreso, pdf, "Reporte general de matrículas");
            }
        });
    }

    /** Reporte 2: valida el código, comprueba el curso y sus matrículas, y envía P_CODIGO_CURSO. */
    @FXML
    private void generarReportePorCurso() {
        final String codigo;
        try {
            codigo = leerCodigoCurso(txtCodigoCurso.getText());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código del curso no válido", e.getMessage());
            txtCodigoCurso.requestFocus();
            txtCodigoCurso.selectAll();
            return;
        }

        ejecutar(new Task<>() {
            @Override
            protected Resultado call() throws Exception {
                Curso curso = cursoDAO.buscarPorCodigo(codigo)
                        .orElseThrow(() -> new CursoNoValidoException(
                                "No existe ningún curso con el código " + codigo + "."));
                if (cursoDAO.contarMatriculas(curso.getIdCurso()) == 0) {
                    throw new CursoNoValidoException("El curso " + codigo + " (" + curso.getNombre()
                            + ") existe, pero no tiene matrículas registradas.");
                }
                JasperPrint impreso = reporteService.generarReportePorCurso(codigo);
                Path pdf = reporteService.exportarPdf(impreso, "reporte_matriculas_" + codigo);
                return new Resultado(impreso, pdf, "Matrículas del curso " + codigo + " - " + curso.getNombre());
            }
        });
    }

    /**
     * Quita los espacios de afuera y valida el código.
     * Lanza IllegalArgumentException con el mensaje que verá el usuario.
     */
    static String leerCodigoCurso(String texto) {
        String codigo = texto == null ? "" : texto.strip();
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Escriba el código del curso, por ejemplo CUR-001.");
        }
        if (codigo.length() > LARGO_MAXIMO_CODIGO) {
            throw new IllegalArgumentException("El código del curso no puede tener más de "
                    + LARGO_MAXIMO_CODIGO + " caracteres. El que escribió tiene " + codigo.length() + ".");
        }
        return codigo;
    }

    private void ejecutar(Task<Resultado> tarea) {
        bloquearBotones(true);
        lblEstado.setText("Generando reporte...");

        tarea.setOnSucceeded(evento -> {
            Resultado resultado = tarea.getValue();
            bloquearBotones(false);
            lblEstado.setText("PDF guardado en reportes-generados/" + resultado.pdf().getFileName());
            reporteService.mostrar(resultado.impreso(), resultado.titulo());
        });

        tarea.setOnFailed(evento -> {
            bloquearBotones(false);
            lblEstado.setText("");
            Throwable error = tarea.getException();
            if (error instanceof CursoNoValidoException) {
                mostrarAlerta(Alert.AlertType.WARNING, "Curso no válido para el reporte", error.getMessage());
            } else if (error instanceof SQLException) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                        "No se pudo conectar con la base de datos bdcapacitacion.\n"
                                + "Revise que PostgreSQL esté encendido y que db.properties sea correcto.\n\n"
                                + "Detalle: " + error.getMessage());
            } else if (error instanceof JRException) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al generar el reporte",
                        "JasperReports no pudo generar el reporte.\n\nDetalle: " + error.getMessage());
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error inesperado",
                        "Ocurrió un error al generar el reporte.\n\nDetalle: " + error);
            }
        });

        Thread hilo = new Thread(tarea, "generador-reportes");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void bloquearBotones(boolean bloquear) {
        btnReporteGeneral.setDisable(bloquear);
        btnReportePorCurso.setDisable(bloquear);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Reportes de capacitación");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.initOwner(txtCodigoCurso.getScene().getWindow());
        alerta.showAndWait();
    }

    /** Lo que devuelve el Task cuando el reporte sale bien. */
    private record Resultado(JasperPrint impreso, Path pdf, String titulo) {
    }
}
