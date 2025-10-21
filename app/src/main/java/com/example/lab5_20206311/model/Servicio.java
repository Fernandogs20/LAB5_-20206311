package com.example.lab5_20206311.model;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Servicio implements Serializable {
    private String id;
    private String nombre;
    private double monto;
    private Date fechaVencimiento;
    private String periodicidad; // "una_vez", "mensual", "bimestral", "trimestral", "anual"
    private String importancia; // "alta", "media", "baja"
    private boolean pagado;
    private int notificationId;

    public Servicio() {
        this.id = String.valueOf(System.currentTimeMillis());
        this.pagado = false;
        this.notificationId = (int) System.currentTimeMillis();
    }

    public Servicio(String nombre, double monto, Date fechaVencimiento,
                    String periodicidad, String importancia) {
        this();
        this.nombre = nombre;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.periodicidad = periodicidad;
        this.importancia = importancia;
    }

    // Calcula la próxima fecha de vencimiento según la periodicidad
    public Date calcularProximaFecha() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(this.fechaVencimiento);

        switch (this.periodicidad) {
            case "mensual":
                calendar.add(Calendar.MONTH, 1);
                break;
            case "bimestral":
                calendar.add(Calendar.MONTH, 2);
                break;
            case "trimestral":
                calendar.add(Calendar.MONTH, 3);
                break;
            case "anual":
                calendar.add(Calendar.YEAR, 1);
                break;
            case "una_vez":
            default:
                return null; // No hay próxima fecha para servicios de una vez
        }

        return calendar.getTime();
    }

    // Calcula días hasta el vencimiento
    public int diasHastaVencimiento() {
        Calendar hoy = Calendar.getInstance();
        Calendar vencimiento = Calendar.getInstance();
        vencimiento.setTime(this.fechaVencimiento);

        // Resetear horas para comparar solo fechas
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);

        vencimiento.set(Calendar.HOUR_OF_DAY, 0);
        vencimiento.set(Calendar.MINUTE, 0);
        vencimiento.set(Calendar.SECOND, 0);
        vencimiento.set(Calendar.MILLISECOND, 0);

        long diffMillis = vencimiento.getTimeInMillis() - hoy.getTimeInMillis();
        return (int) (diffMillis / (24 * 60 * 60 * 1000));
    }

    public String getFechaVencimientoFormateada() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(fechaVencimiento);
    }

    public String getMontoFormateado() {
        return String.format(Locale.getDefault(), "S/. %.2f", monto);
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public Date getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(Date fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(String periodicidad) { this.periodicidad = periodicidad; }

    public String getImportancia() { return importancia; }
    public void setImportancia(String importancia) { this.importancia = importancia; }

    public boolean isPagado() { return pagado; }
    public void setPagado(boolean pagado) { this.pagado = pagado; }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }
}