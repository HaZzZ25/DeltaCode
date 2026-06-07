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

        // --- BLINDAJE ESTRICTO EN TIEMPO REAL ---
        
        // 1. NOMBRE: Letras, numeros y espacios. Maximo 40 caracteres.
        txtNombre.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 40) {
                txtNombre.setText(oldValue);
            } else if (!newValue.matches("[a-zA-Z0-9 \\u00f1\\u00d1\\u00e1\\u00e9\\u00ed\\u00f3\\u00fa\\u00c1\\u00c9\\u00cd\\u00d3\\u00da]*")) {
                txtNombre.setText(newValue.replaceAll("[^a-zA-Z0-9 \\u00f1\\u00d1\\u00e1\\u00e9\\u00ed\\u00f3\\u00fa\\u00c1\\u00c9\\u00cd\\u00d3\\u00da]", ""));
            }
        });

        // 2. MARCA: Letras, numeros y espacios. Maximo 30 caracteres.
        txtMarca.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 30) {
                txtMarca.setText(oldValue);
            } else if (!newValue.matches("[a-zA-Z0-9 \\u00f1\\u00d1\\u00e1\\u00e9\\u00ed\\u00f3\\u00fa\\u00c1\\u00c9\\u00cd\\u00d3\\u00da]*")) {
                txtMarca.setText(newValue.replaceAll("[^a-zA-Z0-9 \\u00f1\\u00d1\\u00e1\\u00e9\\u00ed\\u00f3\\u00fa\\u00c1\\u00c9\\u00cd\\u00d3\\u00da]", ""));
            }
        });

        // 3. PRECIO: Solo numeros y un punto decimal. Maximo 8 caracteres.
        txtPrecio.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 8) {
                txtPrecio.setText(oldValue);
            } else if (!newValue.matches("\\d*(\\.\\d*)?")) {
                txtPrecio.setText(oldValue);
            }
        });

        // 4. STOCK: Solo numeros enteros. Maximo 5 digitos.
        txtStock.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 5) {
                txtStock.setText(oldValue);
            } else if (!newValue.matches("\\d*")) {
                txtStock.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        // ----------------------------------------

        cargarDatos();
        
        // Llamamos a limpiar campos al iniciar para que cargue el SKU automaticamente
        limpiarCampos(null);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(newSel.getSku());
                txtNombre.setText(newSel.getNombre());
                txtMarca.setText(newSel.getMarca());
                txtPrecio.setText(String.valueOf(newSel.getPrecio()));
                txtStock.setText(String.valueOf(newSel.getStock()));
                
                // Siempre bloqueado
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
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg", "*.avif", "*.webp"));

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

    // Metodo de ayuda para validar que los datos no sean basura (Ya no requiere SKU aqui)
    private boolean sonDatosValidos(String nombre, String marca) {
        if (nombre.length() < 4 || !nombre.matches(".*[a-zA-Z].*")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre Invalido", "El nombre es muy corto o invalido. Usa palabras reales.");
            return false;
        }
        if (!marca.isEmpty() && marca.length() < 2) {
            mostrarAlerta(Alert.AlertType.WARNING, "Marca Invalida", "El texto de la marca es demasiado corto.");
            return false;
        }
        return true;
    }

    @FXML
    private void guardarProducto(ActionEvent event) {
        String idStr = txtId.getText().trim();
        String nomStr = txtNombre.getText().trim();
        String marStr = txtMarca.getText().trim();
        String preStr = txtPrecio.getText().trim();
        String stkStr = txtStock.getText().trim();

        if (nomStr.isEmpty() || preStr.isEmpty() || stkStr.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", "Llena todos los campos obligatorios.");
            return;
        }

        if (!sonDatosValidos(nomStr, marStr)) {
            return; 
        }

        try {
            double precioFinal = Double.parseDouble(preStr);
            int stockFinal = Integer.parseInt(stkStr);

            if (precioFinal <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Precio Invalido", "El precio del producto debe ser mayor a $0.00");
                return;
            }

            Producto nuevoProducto = new Producto(
                    idStr, nomStr, marStr,
                    precioFinal, stockFinal, rutaImagenSeleccionada
            );

            productoDAO.guardar(nuevoProducto);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Producto guardado en el catalogo.");
            limpiarCampos(null);
            cargarDatos();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Invalido", "Asegurate de que el precio y el stock sean numeros correctos.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "Ocurrio un error en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarProducto(ActionEvent event) {
        String idStr = txtId.getText().trim();
        String nomStr = txtNombre.getText().trim();
        String marStr = txtMarca.getText().trim();
        String preStr = txtPrecio.getText().trim();
        String stkStr = txtStock.getText().trim();

        // Evitamos que intente actualizar si esta en modo de crear uno nuevo
        if (tablaProductos.getSelectionModel().getSelectedItem() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un producto de la tabla para actualizarlo.");
            return;
        }

        if (nomStr.isEmpty() || preStr.isEmpty() || stkStr.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", "Los campos no pueden quedar vacios.");
            return;
        }

        if (!sonDatosValidos(nomStr, marStr)) {
            return; 
        }

        try {
            double precioFinal = Double.parseDouble(preStr);
            int stockFinal = Integer.parseInt(stkStr);

            if (precioFinal <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Precio Invalido", "El precio del producto debe ser mayor a $0.00");
                return;
            }

            Producto prodModificado = new Producto(
                    idStr, nomStr, marStr,
                    precioFinal, stockFinal, rutaImagenSeleccionada
            );

            productoDAO.actualizar(prodModificado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Producto actualizado correctamente.");
            limpiarCampos(null);
            cargarDatos();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Invalido", "Asegurate de que el precio y el stock sean numeros correctos.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", e.getMessage());
        }
    }

    @FXML
    private void eliminarProducto(ActionEvent event) {
        if (tablaProductos.getSelectionModel().getSelectedItem() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un producto de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setContentText("Seguro que deseas eliminar este producto permanentemente?");
        Optional<ButtonType> opcion = confirmacion.showAndWait();

        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            try {
                productoDAO.eliminar(txtId.getText().trim());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Exito", "Producto eliminado.");
                limpiarCampos(null);
                cargarDatos();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarCampos(ActionEvent event) {
        txtNombre.clear();
        txtMarca.clear();
        txtPrecio.clear();
        txtStock.clear();
        imgPreview.setImage(null);
        rutaImagenSeleccionada = "";
        tablaProductos.getSelectionModel().clearSelection();
        
        // Autogeneramos el SKU y bloqueamos la caja de texto
        try {
            txtId.setText(productoDAO.obtenerSiguienteSKU());
        } catch (SQLException e) {
            txtId.setText("SKU-ERROR");
        }
        txtId.setDisable(true); 
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}