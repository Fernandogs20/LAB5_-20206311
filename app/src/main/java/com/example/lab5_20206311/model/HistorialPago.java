package com.example.lab5_20206311.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistorialPago implements Serializable {
    private String id;
    private String nombreServicio;
    private double montoPagado;
    private Date fechaPago;
    private Date fechaVencimientoOriginal;
    private int diasAnticipacion;

    public HistorialPago() {
        this.id = String.valueOf(System.currentTimeMillis());
        this.fechaPago = new Date();
    }

    public HistorialPago(String nombreServicio, double montoPagado,
                         Date fechaVencimientoOriginal, int diasAnticipacion) {
        this();
        this.nombreServicio = nombreServicio;
        this.montoPagado = montoPagado;
        this.fechaVencimientoOriginal = fechaVencimientoOriginal;
        this.diasAnticipacion = diasAnticipacion;
    }

    public String getFechaPagoFormateada() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(fechaPago);
    }

    public String getMontoFormateado() {
        return String.format(Locale.getDefault(), "S/. %.2f", montoPagado);
    }

    public String getDescripcionAnticipacion() {
        if (diasAnticipacion > 0) {
            return "Pagado " + diasAnticipacion + " día(s) antes";
        } else if (diasAnticipacion == 0) {
            return "Pagado el día de vencimiento";
        } else {
            return "Pagado " + Math.abs(diasAnticipacion) + " día(s) después";
        }
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombreServicio() { return nombreServicio; }
    public void setNombreServicio(String nombreServicio) { this.nombreServicio = nombreServicio; }

    public double getMontoPagado() { return montoPagado; }
    public void setMontoPagado(double montoPagado) { this.montoPagado = montoPagado; }

    public Date getFechaPago() { return fechaPago; }
    public void setFechaPago(Date fechaPago) { this.fechaPago = fechaPago; }

    public Date getFechaVencimientoOriginal() { return fechaVencimientoOriginal; }
    public void setFechaVencimientoOriginal(Date fechaVencimientoOriginal) {
        this.fechaVencimientoOriginal = fechaVencimientoOriginal;
    }

    public int getDiasAnticipacion() { return diasAnticipacion; }
    public void setDiasAnticipacion(int diasAnticipacion) { this.diasAnticipacion = diasAnticipacion; }
}