package com.uacm.pf.farmaplus.dao;

import com.uacm.pf.farmaplus.db.ConexionDB;
import com.uacm.pf.farmaplus.model.Cliente;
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

public class ClienteDAO {

    public ObservableList<Cliente> obtenerTodos() throws SQLException {
        ObservableList<Cliente> lista = FXCollections.observableArrayList();
        String sql = "SELECT * FROM clientes";
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                    rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono"),
                    rs.getString("correo"), rs.getString("membresia"), rs.getInt("descuento")
                ));
            }
        }
        return lista;
    }

    public ObservableList<String> obtenerNombresClientes() throws SQLException {
        ObservableList<String> nombres = FXCollections.observableArrayList();
        String sql = "SELECT nombre FROM clientes";
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                nombres.add(rs.getString("nombre"));
            }
        }
        return nombres;
    }

    public int obtenerDescuentoPorNombre(String nombre) {
        String sql = "SELECT descuento FROM clientes WHERE nombre = ?";
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("descuento");
            }
        } catch (SQLException e) {}
        return 0;
    }

    public void guardar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, telefono, correo, membresia, descuento) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getMembresia());
            ps.setInt(5, c.getDescuento());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, telefono=?, correo=?, membresia=?, descuento=? WHERE id=?";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getMembresia());
            ps.setInt(5, c.getDescuento());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}