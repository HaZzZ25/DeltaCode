package com.uacm.pf.farmaplus.dao;

import com.uacm.pf.farmaplus.db.ConexionDB;
import com.uacm.pf.farmaplus.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author hazel
 */


public class ProductoDAO {

    public ObservableList<Producto> obtenerTodos() throws SQLException {
        ObservableList<Producto> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM productos";
        
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                lista.add(new Producto(
                        rs.getString("sku"), rs.getString("nombre"), rs.getString("marca"),
                        rs.getDouble("precio"), rs.getInt("stock"), rs.getString("imagen_path")
                ));
            }
        }
        return lista;
    }

    public ObservableList<Producto> buscarPorFiltro(String filtro) throws SQLException {
        ObservableList<Producto> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR sku LIKE ?";
        
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, "%" + filtro + "%");
            ps.setString(2, "%" + filtro + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                lista.add(new Producto(
                        rs.getString("sku"), rs.getString("nombre"), rs.getString("marca"),
                        rs.getDouble("precio"), rs.getInt("stock"), rs.getString("imagen_path")
                ));
            }
        }
        return lista;
    }

    public void guardar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (sku, nombre, marca, precio, stock, imagen_path) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getMarca());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getImagenPath());
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre=?, marca=?, precio=?, stock=?, imagen_path=? WHERE sku=?";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarca());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getImagenPath());
            ps.setString(6, p.getSku());
            ps.executeUpdate();
        }
    }

    public void eliminar(String sku) throws SQLException {
        String sql = "DELETE FROM productos WHERE sku=?";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku);
            ps.executeUpdate();
        }
    }
    
    // Nuevo metodo para autogenerar el SKU
    public String obtenerSiguienteSKU() throws SQLException {
        // Ordenamos de forma descendente para obtener el mas alto
        String sql = "SELECT sku FROM productos ORDER BY sku DESC LIMIT 1";
        
        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                String ultimoSku = rs.getString("sku"); // Ejemplo: "SKU-009"
                try {
                    // Extraemos solo el numero, le sumamos 1 y le volvemos a poner el formato
                    int numero = Integer.parseInt(ultimoSku.replace("SKU-", ""));
                    return String.format("SKU-%03d", numero + 1);
                } catch (Exception e) {
                    return "SKU-001"; // Por si hay un error de lectura
                }
            }
        }
        return "SKU-001"; // Si la tabla esta completamente vacia, empezamos en 001
    }
    
}