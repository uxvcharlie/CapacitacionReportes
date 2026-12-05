module com.uam.capacitacion {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;                        // Connection y PreparedStatement (JDBC)
    requires java.desktop;                    // JasperViewer es una ventana Swing
    requires net.sf.jasperreports.core;       // compilar, llenar y mostrar los reportes
    requires net.sf.jasperreports.pdf;        // exportar a PDF
    requires net.sf.jasperreports.fonts;      // fuente DejaVu Sans (tildes y ñ en el PDF)
}
