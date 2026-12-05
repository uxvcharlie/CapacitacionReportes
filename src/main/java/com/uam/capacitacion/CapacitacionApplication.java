package com.uam.capacitacion;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Punto de entrada: carga la pantalla reportes-matriculas.fxml. */
public class CapacitacionApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                CapacitacionApplication.class.getResource("reportes-matriculas.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Reportes de capacitación");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
