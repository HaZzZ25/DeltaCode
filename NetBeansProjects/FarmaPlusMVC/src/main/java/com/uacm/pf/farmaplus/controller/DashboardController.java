package com.uacm.pf.farmaplus.controller;

import com.uacm.pf.farmaplus.App;
import com.uacm.pf.farmaplus.model.Sesion;
import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML private StackPane contentArea;
    @FXML private Button btnProductos;
    @FXML private Button btnReportes;
    @FXML private Button btnCerrarSesion;

    @FXML
    public void initialize() {
        if ("Vendedor".equals(Sesion.rolActual)) {
            btnProductos.setVisible(false);
            btnProductos.setManaged(false);
            btnReportes.setVisible(false);
            btnReportes.setManaged(false);
        }

        if (btnCerrarSesion != null) {
            btnCerrarSesion.getStyleClass().add("btn-rojo");
        }
    }

    private void cargarVentana(String archivoFxml) {
        try {
            URL recurso = App.class.getResource("/com/uacm/pf/farmaplus/" + archivoFxml + ".fxml");

            if (recurso == null) {
                System.out.println("No se encontró el FXML: " + archivoFxml + ".fxml");
                return;
            }

            Parent vista = FXMLLoader.load(recurso);
            contentArea.getChildren().clear();
            contentArea.getChildren().add(vista);

        } catch (IOException e) {
            System.out.println("Error al intentar cargar la vista: " + archivoFxml);
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirVentas(ActionEvent event) {
        cargarVentana("Ventas");
    }

    @FXML
    private void abrirProductos(ActionEvent event) {
        cargarVentana("Productos");
    }

    @FXML
    private void abrirClientes(ActionEvent event) {
        cargarVentana("Cliente");
    }

    @FXML
    private void abrirReportes(ActionEvent event) {
        cargarVentana("Reportes");
    }

    @FXML
    private void cerrarSesion(ActionEvent event) throws IOException {
        Sesion.rolActual = "";
        Sesion.usuarioActual = "";
        App.setRoot("Login");
    }
}