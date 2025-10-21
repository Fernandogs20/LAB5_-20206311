package com.example.lab5_20206311.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.lab5_20206311.model.Servicio;
import com.example.lab5_20206311.model.HistorialPago;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static final String PREF_NAME = "RecordatorioPagos";
    private static final String KEY_SERVICIOS = "servicios";
    private static final String KEY_HISTORIAL = "historial_pagos";

    private SharedPreferences preferences;
    private Gson gson;

    public StorageManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Métodos para Servicios
    public void guardarServicios(List<Servicio> servicios) {
        String json = gson.toJson(servicios);
        preferences.edit().putString(KEY_SERVICIOS, json).apply();
    }

    public List<Servicio> cargarServicios() {
        String json = preferences.getString(KEY_SERVICIOS, null);
        if (json == null) {
            return new ArrayList<>();
        }

        Type listType = new TypeToken<List<Servicio>>(){}.getType();
        List<Servicio> servicios = gson.fromJson(json, listType);
        return servicios != null ? servicios : new ArrayList<>();
    }

    public void agregarServicio(Servicio servicio) {
        List<Servicio> servicios = cargarServicios();
        servicios.add(servicio);
        guardarServicios(servicios);
    }

    public void actualizarServicio(Servicio servicioActualizado) {
        List<Servicio> servicios = cargarServicios();
        for (int i = 0; i < servicios.size(); i++) {
            if (servicios.get(i).getId().equals(servicioActualizado.getId())) {
                servicios.set(i, servicioActualizado);
                break;
            }
        }
        guardarServicios(servicios);
    }

    public void eliminarServicio(String servicioId) {
        List<Servicio> servicios = cargarServicios();
        servicios.removeIf(servicio -> servicio.getId().equals(servicioId));
        guardarServicios(servicios);
    }

    public Servicio buscarServicioPorId(String id) {
        List<Servicio> servicios = cargarServicios();
        for (Servicio servicio : servicios) {
            if (servicio.getId().equals(id)) {
                return servicio;
            }
        }
        return null;
    }

    // Métodos para Historial de Pagos
    public void guardarHistorial(List<HistorialPago> historial) {
        String json = gson.toJson(historial);
        preferences.edit().putString(KEY_HISTORIAL, json).apply();
    }

    public List<HistorialPago> cargarHistorial() {
        String json = preferences.getString(KEY_HISTORIAL, null);
        if (json == null) {
            return new ArrayList<>();
        }

        Type listType = new TypeToken<List<HistorialPago>>(){}.getType();
        List<HistorialPago> historial = gson.fromJson(json, listType);
        return historial != null ? historial : new ArrayList<>();
    }

    public void agregarHistorialPago(HistorialPago pago) {
        List<HistorialPago> historial = cargarHistorial();
        historial.add(0, pago); // Agregar al inicio para mostrar los más recientes primero
        guardarHistorial(historial);
    }

    public void limpiarTodo() {
        preferences.edit().clear().apply();
    }
}