package com.uacm.pf.farmaplus.controller;

import com.uacm.pf.farmaplus.dao.ReporteDAO;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import java.util.Map;

public class ReportesController {

    @FXML private Label lblVentasDia;
    @FXML private Label lblMembresias;
    @FXML private BarChart<String, Number> graficaVentas;

    private ReporteDAO reporteDAO = new ReporteDAO(); // Instanciamos DAO

    @FXML
    public void initialize() {
        cargarTarjetas();
        cargarGrafica();
    }

    private void cargarTarjetas() {
        double total = reporteDAO.obtenerVentasDeHoy();
        lblVentasDia.setText("$" + String.format("%.2f", total));

        int totalMembresias = reporteDAO.obtenerTotalMembresias();
        lblMembresias.setText(totalMembresias + " Membresías");
    }

    private void cargarGrafica() {
        graficaVentas.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ventas de Hoy");

        Map<String, Double> ventasPorHora = reporteDAO.obtenerVentasPorHoraHoy();

        for (Map.Entry<String, Double> entry : ventasPorHora.entrySet()) {
            serie.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        graficaVentas.getData().add(serie);
    }
}