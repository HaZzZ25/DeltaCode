package com.uacm.pf.farmaplus.dao;

import com.uacm.pf.farmaplus.db.ConexionDB;
import com.uacm.pf.farmaplus.model.Sesion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author hazel
 */


public class UsuarioDAO {

    // Extraemos la logica de base de datos del LoginController
    public boolean validarLogin(String usuario, String password) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND password = ?";
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Sesion.usuarioActual = rs.getString("nombre");
                Sesion.rolActual = rs.getString("rol");
                return true;
            }
        }
        return false;
    }

    public void registrarUsuario(String nombre, String usuario, String password) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, usuario, password, rol) VALUES (?, ?, ?, 'Vendedor')";
        try (Connection con = ConexionDB.conectar(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, usuario);
            ps.setString(3, password);
            ps.executeUpdate();
        }
    }
}