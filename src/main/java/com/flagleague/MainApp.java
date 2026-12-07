package com.flagleague;

import java.io.IOException;
import java.net.URL;

import com.flagleague.bootstrap.AppBootstrap;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        AppBootstrap bootstrap = new AppBootstrap();

        URL vista = MainApp.class.getResource("/fxml/main.fxml");
        if (vista == null) {
            throw new IllegalStateException("No se encontró /fxml/main.fxml");
        }

        FXMLLoader loader = new FXMLLoader(vista);
        loader.setControllerFactory(bootstrap.getControllerFactory());
        Parent raiz = loader.load();

        Scene escena = new Scene(raiz, 900, 560);
        URL estilos = MainApp.class.getResource("/css/flagleague.css");
        if (estilos != null) {
            escena.getStylesheets().add(estilos.toExternalForm());
        }
        stage.setTitle("FlagLeague Manager");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}