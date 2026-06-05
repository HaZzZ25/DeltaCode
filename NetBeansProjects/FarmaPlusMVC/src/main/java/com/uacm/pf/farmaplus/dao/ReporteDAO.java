package com.uacm.pf.farmaplus.dao;

import com.uacm.pf.farmaplus.db.ConexionDB;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author hazel
 */

public class ReporteDAO {

    public double obtenerVentasDeHoy() {
        String sql = "SELECT SUM(total) as total_dia FROM ventas WHERE DATE(fecha) = CURDATE()";
        try (Connection con = ConexionDB.conectar(); 
             Statement st = con.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("total_dia");
        } catch (SQLException e) { }
        return 0.0;
    }

    public int obtenerTotalMembresias() {
        String sql = "SELECT COUNT(*) as total_mem FROM clientes WHERE membresia != 'Ninguna'";
        try (Connection con = ConexionDB.conectar(); 
             Statement st = con.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("total_mem");
        } catch (SQLException e) { }
        return 0;
    }

    public Map<String, Double> obtenerVentasPorHoraHoy() {
        Map<String, Double> ventasPorHora = new LinkedHashMap<>();
        for (int i = 8; i <= 23; i++) {
            ventasPorHora.put(i + ":00", 0.0);
        }

        String sql = "SELECT HOUR(fecha) as hora, SUM(total) as monto FROM ventas WHERE DATE(fecha) = CURDATE() GROUP BY HOUR(fecha)";
        try (Connection con = ConexionDB.conectar(); 
             Statement st = con.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String horaStr = rs.getString("hora") + ":00";
                ventasPorHora.put(horaStr, rs.getDouble("monto"));
            }
        } catch (SQLException e) {}
        
        return ventasPorHora;
    }
}