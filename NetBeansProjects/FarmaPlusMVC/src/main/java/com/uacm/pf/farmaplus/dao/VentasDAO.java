package com.uacm.pf.farmaplus.dao;

import com.uacm.pf.farmaplus.db.ConexionDB;
import com.uacm.pf.farmaplus.model.DetalleVenta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 *
 * @author hazel
 */

public class VentasDAO {

    public void procesarVenta(double totalVenta, String vendedor, List<DetalleVenta> listaCarrito) throws SQLException, Exception {
        Connection con = null;
        try {
            con = ConexionDB.conectar();
            con.setAutoCommit(false); // Iniciamos transaccion

            // 1. Validar Stock real
            String sqlCheck = "SELECT stock, nombre FROM productos WHERE sku = ?";
            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                for (DetalleVenta det : listaCarrito) {
                    psCheck.setString(1, det.getProductoObj().getSku());
                    ResultSet rs = psCheck.executeQuery();
                    if (rs.next() && rs.getInt("stock") < det.getCantidad()) {
                        throw new Exception("El producto " + rs.getString("nombre") + " no tiene stock suficiente.");
                    }
                }
            }

            // 2. Insertar en ventas
            String sqlVenta = "INSERT INTO ventas (total, vendedor) VALUES (?, ?)";
            int idVenta = 0;
            try (PreparedStatement psV = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psV.setDouble(1, totalVenta);
                psV.setString(2, vendedor != null ? vendedor : "Vendedor");
                psV.executeUpdate();
                ResultSet rsKeys = psV.getGeneratedKeys();
                if(rsKeys.next()) idVenta = rsKeys.getInt(1);
            }

            // 3. Insertar detalles y actualizar stock
            String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, sku_producto, cantidad, precio_unitario) VALUES (?,?,?,?)";
            String sqlUpdateStock = "UPDATE productos SET stock = stock - ? WHERE sku = ?";
            
            try (PreparedStatement psD = con.prepareStatement(sqlDetalle);
                 PreparedStatement psS = con.prepareStatement(sqlUpdateStock)) {
                
                for (DetalleVenta d : listaCarrito) {
                    // Detalle
                    psD.setInt(1, idVenta);
                    psD.setString(2, d.getProductoObj().getSku());
                    psD.setInt(3, d.getCantidad());
                    psD.setDouble(4, d.getPrecio());
                    psD.executeUpdate();

                    // Restar stock
                    psS.setInt(1, d.getCantidad());
                    psS.setString(2, d.getProductoObj().getSku());
                    psS.executeUpdate();
                }
            }

            con.commit(); // Todo salio bien, guardamos cambios permanentemente
        } catch (SQLException e) {
            if (con != null) con.rollback(); // Si hay error, deshacemos la BD
            throw e;
        } finally {
            if (con != null) con.close();
        }
    }
}
