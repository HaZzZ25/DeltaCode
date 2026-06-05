package com.uacm.pf.farmaplus.controller;

import com.uacm.pf.farmaplus.dao.ClienteDAO;
import com.uacm.pf.farmaplus.dao.ProductoDAO;
import com.uacm.pf.farmaplus.dao.VentasDAO;
import com.uacm.pf.farmaplus.model.DetalleVenta;
import com.uacm.pf.farmaplus.model.Producto;
import com.uacm.pf.farmaplus.model.Sesion;
import java.io.File;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class VentasController {

    @FXML private FlowPane panelCatalogo;
    @FXML private TextField txtBuscarProducto;
    @FXML private TableView<DetalleVenta> tablaCarrito;
    @FXML private TableColumn<DetalleVenta, String> colProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colPrecio;
    @FXML private TableColumn<DetalleVenta, Double> colSubtotal;
    @FXML private ComboBox<String> comboClientes;
    @FXML private Label lblSubtotal, lblTotal, lblDescuento;

    private ObservableList<DetalleVenta> listaCarrito = FXCollections.observableArrayList();
    private double totalVenta = 0.0;
    private int descuentoActual = 0;

    private ProductoDAO productoDAO = new ProductoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private VentasDAO ventaDAO = new VentasDAO();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarCatalogo("");
        cargarClientes();
        comboClientes.setOnAction(e -> calcularTotal());
    }

    @FXML
    private void buscarEnCatalogo(ActionEvent event) {
        cargarCatalogo(txtBuscarProducto.getText());
    }

    private void configurarTabla() {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaCarrito.setItems(listaCarrito);
    }

    private void cargarClientes() {
        try {
            ObservableList<String> nombres = clienteDAO.obtenerNombresClientes();
            comboClientes.setItems(nombres);
            if (!nombres.isEmpty()) comboClientes.getSelectionModel().selectFirst();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void cargarCatalogo(String filtro) {
        panelCatalogo.getChildren().clear();
        try {
            ObservableList<Producto> productos = filtro.isEmpty() ? productoDAO.obtenerTodos() : productoDAO.buscarPorFiltro(filtro);
            for (Producto p : productos) {
                panelCatalogo.getChildren().add(crearTarjeta(p));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private VBox crearTarjeta(Producto p) {
        VBox t = new VBox(5);
        t.setAlignment(Pos.CENTER);
        t.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        ImageView img = new ImageView();
        String rutaImagen = p.getImagenPath();
        
        if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
            try {
                if (rutaImagen.startsWith("file:") || rutaImagen.startsWith("http:")) {
                    img.setImage(new Image(rutaImagen));
                } else {
                    String nombreArchivo = new File(rutaImagen).getName().trim();
                    File archivoFisico = new File("src/main/resources/com/uacm/pf/farmaplus/imagenes/" + nombreArchivo);
                    
                    if (archivoFisico.exists()) {
                        img.setImage(new Image(archivoFisico.toURI().toString()));
                    }
                }
            } catch (Exception e) {
                System.out.println("Error al cargar imagen " + rutaImagen + " : " + e.getMessage());
            }
        }

        img.setFitHeight(50); img.setFitWidth(50);

        int stockMaximo = p.getStock() > 0 ? p.getStock() : 1;
        Spinner<Integer> sp = new Spinner<>(1, stockMaximo, 1);
        sp.setPrefWidth(60);

        Button btn = new Button("Agregar");
        btn.setStyle("-fx-background-color: #449d6b; -fx-text-fill: white; -fx-cursor: hand;");

        if (p.getStock() <= 0) {
            btn.setDisable(true); sp.setDisable(true);
            btn.setText("Agotado");
            btn.setStyle("-fx-background-color: #9e9e9e; -fx-text-fill: white;");
        } else {
            btn.setOnAction(e -> {
                DetalleVenta itemExistente = null;
                for (DetalleVenta det : listaCarrito) {
                    if (det.getProductoObj().getSku().equals(p.getSku())) {
                        itemExistente = det; break;
                    }
                }

                int cantidadDeseada = sp.getValue();
                int cantidadFutura = (itemExistente != null) ? itemExistente.getCantidad() + cantidadDeseada : cantidadDeseada;

                if (cantidadFutura > p.getStock()) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Stock Insuficiente"); alerta.setHeaderText(null);
                    alerta.setContentText("No puedes agregar mas. Solo hay " + p.getStock() + " unidades.");
                    alerta.showAndWait();
                    return;
                }

                if (itemExistente != null) { itemExistente.sumarCantidad(cantidadDeseada); } 
                else { listaCarrito.add(new DetalleVenta(p, cantidadDeseada)); }
                
                tablaCarrito.refresh();
                calcularTotal();
                
                // Restablecemos el contador a 1
                sp.getValueFactory().setValue(1);
            });
        }

        HBox controles = new HBox(5); controles.setAlignment(Pos.CENTER); controles.getChildren().addAll(sp, btn);
        t.getChildren().addAll(img, new Label(p.getNombre()), new Label("$" + p.getPrecio()), new Label("Stock: " + p.getStock()), controles);
        return t;
    }

    private void calcularTotal() {
        double sub = 0;
        for (DetalleVenta d : listaCarrito) sub += d.getSubtotal();

        descuentoActual = clienteDAO.obtenerDescuentoPorNombre(comboClientes.getValue());
        double desc = sub * (descuentoActual / 100.0);
        totalVenta = sub - desc;
        
        lblSubtotal.setText("Subtotal: $" + String.format("%.2f", sub));
        lblDescuento.setText("Descuento: $" + String.format("%.2f", desc));
        lblTotal.setText("Total: $" + String.format("%.2f", totalVenta) + " (-" + descuentoActual + "%)");
    }

    // --- 1. ELIMINAR (Quitar Producto) ---
    @FXML
    private void quitarProducto(ActionEvent event) {
        DetalleVenta productoSeleccionado = tablaCarrito.getSelectionModel().getSelectedItem();
        
        if (productoSeleccionado == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Atencion");
            alerta.setHeaderText(null);
            alerta.setContentText("Primero debes seleccionar un producto de la tabla para quitarlo.");
            alerta.showAndWait();
            return;
        }
        
        listaCarrito.remove(productoSeleccionado);
        tablaCarrito.refresh();
        calcularTotal();
    }

    // --- 2. EDITAR ANTES DE FINALIZAR LA VENTA ---
    @FXML
    private void editarProducto(ActionEvent event) {
        DetalleVenta productoSeleccionado = tablaCarrito.getSelectionModel().getSelectedItem();
        
        if (productoSeleccionado == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Atencion");
            alerta.setHeaderText(null);
            alerta.setContentText("Primero selecciona un producto de la tabla para editar su cantidad.");
            alerta.showAndWait();
            return;
        }
        
        // Creamos una ventanita de dialogo para pedir la nueva cantidad
        TextInputDialog dialogo = new TextInputDialog(String.valueOf(productoSeleccionado.getCantidad()));
        dialogo.setTitle("Editar Cantidad");
        dialogo.setHeaderText("Modificar cantidad de: " + productoSeleccionado.getNombre());
        dialogo.setContentText("Nueva cantidad:");
        
        Optional<String> resultado = dialogo.showAndWait();
        if (resultado.isPresent()) {
            try {
                int nuevaCantidad = Integer.parseInt(resultado.get().trim());
                
                if (nuevaCantidad <= 0) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Cantidad Invalida");
                    alerta.setHeaderText(null);
                    alerta.setContentText("La cantidad debe ser mayor a 0. Si quieres quitar el producto, usa el boton de Eliminar.");
                    alerta.showAndWait();
                    return;
                }
                
                int stockDisponible = productoSeleccionado.getProductoObj().getStock();
                if (nuevaCantidad > stockDisponible) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Stock Insuficiente");
                    alerta.setHeaderText(null);
                    alerta.setContentText("No puedes poner esa cantidad. Solo hay " + stockDisponible + " unidades en inventario.");
                    alerta.showAndWait();
                    return;
                }
                
                // Actualizamos la cantidad en el carrito sumando la diferencia
                int diferencia = nuevaCantidad - productoSeleccionado.getCantidad();
                productoSeleccionado.sumarCantidad(diferencia);
                
                tablaCarrito.refresh();
                calcularTotal();
                
            } catch (NumberFormatException e) {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Formato Invalido");
                alerta.setHeaderText(null);
                alerta.setContentText("Debes ingresar un numero entero valido.");
                alerta.showAndWait();
            }
        }
    }

    // --- 3. CANCELAR VENTA (Vaciar Carrito) ---
    @FXML
    private void cancelarVenta(ActionEvent event) {
        if (listaCarrito.isEmpty()) return;
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar Venta");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Estas seguro de que deseas vaciar el carrito y cancelar la venta actual?");
        
        Optional<ButtonType> opcion = confirmacion.showAndWait();
        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            listaCarrito.clear();
            calcularTotal();
        }
    }

    @FXML
    private void completarVenta(ActionEvent event) {
        if (listaCarrito.isEmpty()) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Carrito Vacio");
            alerta.setHeaderText(null);
            alerta.setContentText("Agrega productos al carrito antes de cobrar.");
            alerta.showAndWait();
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Venta");
        confirmacion.setHeaderText("Vas a realizar un cobro");
        confirmacion.setContentText("¿Deseas finalizar la venta por un total de $" + String.format("%.2f", totalVenta) + "?");

        Optional<ButtonType> opcion = confirmacion.showAndWait();
        
        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            try {
                ventaDAO.procesarVenta(totalVenta, Sesion.usuarioActual, listaCarrito);
                new Alert(Alert.AlertType.INFORMATION, "¡Venta Guardada con Exito!").showAndWait();
                listaCarrito.clear();
                calcularTotal();
                cargarCatalogo(""); 
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Error al procesar la venta: " + e.getMessage()).showAndWait();
            }
        }
    }
}