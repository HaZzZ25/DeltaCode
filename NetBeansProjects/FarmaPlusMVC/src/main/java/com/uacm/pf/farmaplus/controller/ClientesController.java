package com.uacm.pf.farmaplus.controller;

import com.uacm.pf.farmaplus.dao.ClienteDAO;
import com.uacm.pf.farmaplus.model.Cliente;
import java.sql.SQLException;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientesController {

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private ComboBox<String> comboMembresia;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colMembresia;
    @FXML private TableColumn<Cliente, Integer> colDescuento;

    private ClienteDAO clienteDAO = new ClienteDAO(); 

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colMembresia.setCellValueFactory(new PropertyValueFactory<>("membresia"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));

        comboMembresia.setItems(FXCollections.observableArrayList("Ninguna", "Bronce", "Plata", "Oro"));
        comboMembresia.getSelectionModel().selectFirst();

        // --- BLINDAJE EXTREMO EN TIEMPO REAL ---

        // 1. EL NOMBRE SOLO ACEPTA LETRAS Y ESPACIOS (Bloquea numeros y simbolos raros)
        txtNombre.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[a-zA-ZñÑ ]*")) {
                txtNombre.setText(newValue.replaceAll("[^a-zA-ZñÑ ]", ""));
            }
        });

        // 2. EL TELEFONO SOLO ACEPTA NUMEROS (Bloquea letras y simbolos raros)
        txtTelefono.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtTelefono.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // ---------------------------------------

        txtId.setDisable(true);

        cargarDatos();
        
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(String.valueOf(newSel.getId()));
                txtNombre.setText(newSel.getNombre());
                txtTelefono.setText(newSel.getTelefono());
                txtCorreo.setText(newSel.getCorreo());
                comboMembresia.setValue(newSel.getMembresia());
            }
        });
    }

    private void cargarDatos() {
        try {
            tablaClientes.setItems(clienteDAO.obtenerTodos());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int calcularDescuento(String membresia) {
        switch(membresia) {
            case "Bronce": return 5;
            case "Plata": return 10;
            case "Oro": return 15;
            default: return 0;
        }
    }

    @FXML
    private void guardarCliente(ActionEvent event) {
        if(txtNombre.getText().trim().isEmpty() || txtTelefono.getText().trim().isEmpty()){
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "¡El nombre y el telefono son obligatorios!");
            return;
        }

        String mem = comboMembresia.getValue();
        int desc = calcularDescuento(mem);
        Cliente nuevoCliente = new Cliente(0, txtNombre.getText().trim(), txtTelefono.getText().trim(), txtCorreo.getText().trim(), mem, desc);

        try {
            clienteDAO.guardar(nuevoCliente);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Cliente guardado. El descuento se asigno en " + desc + "%");
            limpiarCampos(null); 
            cargarDatos(); 
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", e.getMessage());
        }
    }

    @FXML
    private void actualizarCliente(ActionEvent event) {
        if(txtId.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "¡Primero selecciona un cliente de la tabla para actualizarlo!");
            return;
        }
        
        if(txtNombre.getText().trim().isEmpty() || txtTelefono.getText().trim().isEmpty()){
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "¡El nombre y el telefono no pueden estar vacios!");
            return;
        }

        String mem = comboMembresia.getValue();
        int desc = calcularDescuento(mem);
        
        try {
            int idFinal = Integer.parseInt(txtId.getText().trim());
            Cliente cliModificado = new Cliente(idFinal, txtNombre.getText().trim(), txtTelefono.getText().trim(), txtCorreo.getText().trim(), mem, desc);

            clienteDAO.actualizar(cliModificado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "¡Cliente actualizado con exito!");
            limpiarCampos(null);
            cargarDatos();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error Critico", "El sistema no pudo leer el ID del cliente. Intenta seleccionarlo de nuevo.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", e.getMessage());
        }
    }

    @FXML
    private void eliminarCliente(ActionEvent event) {
        if(txtId.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "¡Selecciona un cliente de la tabla para eliminarlo!");
            return;
        }
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setContentText("¿Seguro que deseas eliminar este cliente?");
        Optional<ButtonType> opcion = confirmacion.showAndWait();
        
        if(opcion.isPresent() && opcion.get() == ButtonType.OK) {
            try {
                int idFinal = Integer.parseInt(txtId.getText().trim());
                clienteDAO.eliminar(idFinal);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "¡Cliente eliminado del sistema!");
                limpiarCampos(null);
                cargarDatos();
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error Critico", "El ID no es valido.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarCampos(ActionEvent event) {
        txtId.clear(); txtNombre.clear(); txtTelefono.clear(); txtCorreo.clear();
        comboMembresia.getSelectionModel().selectFirst();
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo); alerta.setHeaderText(null); alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}