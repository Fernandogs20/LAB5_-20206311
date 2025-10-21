package com.example.lab5_20206311.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String servicioNombre = intent.getStringExtra("servicio_nombre");
        double servicioMonto = intent.getDoubleExtra("servicio_monto", 0.0);
        String importancia = intent.getStringExtra("importancia");

        if (servicioNombre != null) {
            NotificationManager.mostrarNotificacion(context, servicioNombre, servicioMonto, importancia);
        }
    }
}