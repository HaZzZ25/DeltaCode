package com.uacm.pf.farmaplus.controller;

import com.uacm.pf.farmaplus.dao.ProductoDAO;
import com.uacm.pf.farmaplus.model.Producto;
import java.io.File;
import java.sql.SQLException;
import java.util.Optional;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class ProductosController {

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private ImageView imgPreview;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colMarca;
    @FXML private TableColumn<Producto, Double> colPrecioProd;
    @FXML private TableColumn<Producto, Integer> colStock;

    private String rutaImagenSeleccionada = "";
    private ProductoDAO productoDAO = new ProductoDAO(); 

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colPrecioProd.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // --- NUEVAS VALIDACIONES ESTRICTAS ---
        
        // El precio solo acepta numeros y un solo punto decimal
        txtPrecio.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                txtPrecio.setText(oldValue);
            }
        });

        // El stock solo acepta numeros enteros (sin letras ni signos)
        txtStock.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtStock.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        
        // -------------------------------------

        cargarDatos();

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(newSel.getSku());
                txtNombre.setText(newSel.getNombre());
                txtMarca.setText(newSel.getMarca());
                txtPrecio.setText(String.valueOf(newSel.getPrecio()));
                txtStock.setText(String.valueOf(newSel.getStock()));
                txtId.setDisable(true);

                rutaImagenSeleccionada = newSel.getImagenPath();
                
                if (rutaImagenSeleccionada != null && !rutaImagenSeleccionada.trim().isEmpty()) {
                    try {
                        if (rutaImagenSeleccionada.startsWith("file:") || rutaImagenSeleccionada.startsWith("http:")) {
                            imgPreview.setImage(new Image(rutaImagenSeleccionada));
                        } else {
                            String nombreArchivo = new File(rutaImagenSeleccionada).getName().trim(); 
                            
                            String rutaDirectorioProyecto = System.getProperty("user.dir");
                            String rutaRelativaImagenes = "/src/main/resources/com/uacm/pf/farmaplus/imagenes/";
                            File archivoFisico = new File(rutaDirectorioProyecto + rutaRelativaImagenes + nombreArchivo);
                            
                            if (archivoFisico.exists()) {
                                imgPreview.setImage(new Image(archivoFisico.toURI().toString()));
                            } else {
                                imgPreview.setImage(null); 
                            }
                        }
                    } catch (Exception e) {
                        imgPreview.setImage(null);
                    }
                } else {
                    imgPreview.setImage(null);
                }
            }
        });
    }

    @FXML
    private void subirImagen(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar Imagen del Producto");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg"));

        File rutaPredeterminada = new File(System.getProperty("user.dir") + "/src/main/resources/com/uacm/pf/farmaplus/imagenes");

        if (rutaPredeterminada.exists() && rutaPredeterminada.isDirectory()) {
            fc.setInitialDirectory(rutaPredeterminada);
        }

        File archivo = fc.showOpenDialog(null);

        if (archivo != null) {
            imgPreview.setImage(new Image(archivo.toURI().toString())); 
            rutaImagenSeleccionada = archivo.getName(); 
        }
    }

    private void cargarDatos() {
        try {
            ObservableList<Producto> listaProductos = productoDAO.obtenerTodos();
            tablaProductos.setItems(listaProductos);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar", e.getMessage());
        }
    }

    @FXML
    private void guardarProducto(ActionEvent event) {
        if (txtId.getText().isEmpty() || txtNombre.getText().isEmpty() || txtPrecio.getText().isEmpty() || txtStock.getText().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error", "Llena todos los campos obligatorios.");
            return;
        }

        // Bloque TRY-CATCH para evitar cierres inesperados por datos corruptos
        try {
            double precioFinal = Double.parseDouble(txtPrecio.getText());
            int stockFinal = Integer.parseInt(txtStock.getText());

            Producto nuevoProducto = new Producto(
                    txtId.getText(), txtNombre.getText(), txtMarca.getText(),
                    precioFinal, stockFinal, rutaImagenSeleccionada
            );

            productoDAO.guardar(nuevoProducto); 
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Producto guardado.");
            limpiarCampos(null);
            cargarDatos();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Invalido", "Asegurate de que el precio y el stock contengan numeros correctos.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", e.getMessage());
        }
    }

    @FXML
    private void actualizarProducto(ActionEvent event) {
        if (txtId.getText().isEmpty()) {
            return;
        }

        // Bloque TRY-CATCH de seguridad
        try {
            double precioFinal = Double.parseDouble(txtPrecio.getText());
            int stockFinal = Integer.parseInt(txtStock.getText());

            Producto prodModificado = new Producto(
                    txtId.getText(), txtNombre.getText(), txtMarca.getText(),
                    precioFinal, stockFinal, rutaImagenSeleccionada
            );

            productoDAO.actualizar(prodModificado); 
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Producto actualizado.");
            limpiarCampos(null);
            cargarDatos();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Invalido", "Asegurate de que el precio y el stock contengan numeros correctos.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void eliminarProducto(ActionEvent event) {
        if (txtId.getText().isEmpty()) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setContentText("¿Seguro que deseas eliminar este producto?");
        Optional<ButtonType> opcion = confirmacion.showAndWait();

        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            try {
                productoDAO.eliminar(txtId.getText()); 
                limpiarCampos(null);
                cargarDatos();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarCampos(ActionEvent event) {
        txtId.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtPrecio.clear();
        txtStock.clear();
        imgPreview.setImage(null);
        rutaImagenSeleccionada = "";
        txtId.setDisable(false);
        tablaProductos.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}