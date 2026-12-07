package com.flagleague.presentation.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML
    private BorderPane raiz;

    @FXML
    private void initialize() {
        mostrar("/fxml/dashboard.fxml");
    }

    @FXML
    private void irInicio() {
        mostrar("/fxml/dashboard.fxml");
    }

    @FXML
    private void irEquipos() {
        mostrar("/fxml/equipos.fxml");
    }

    private void mostrar(String ruta) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(ruta));
            raiz.setCenter(vista);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar " + ruta, e);
        }
    }
}