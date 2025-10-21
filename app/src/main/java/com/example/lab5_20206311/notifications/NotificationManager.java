package com.example.lab5_20206311.notifications;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.lab5_20206311.R;
import com.example.lab5_20206311.model.Servicio;
import com.example.lab5_20206311.MainActivity;
import java.util.Calendar;

public class NotificationManager {

    public static final String CHANNEL_HIGH = "payments_high";
    public static final String CHANNEL_DEFAULT = "payments_default";
    public static final String CHANNEL_LOW = "payments_low";

    private Context context;
    private android.app.NotificationManager notificationManager;

    public NotificationManager(Context context) {
        this.context = context;
        this.notificationManager = (android.app.NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            // Canal de alta prioridad
            NotificationChannel channelHigh = new NotificationChannel(
                    CHANNEL_HIGH,
                    "Pagos de Alta Prioridad",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            channelHigh.setDescription("Notificaciones para servicios de alta importancia");
            channelHigh.enableVibration(true);
            channelHigh.enableLights(true);

            // Canal de prioridad por defecto
            NotificationChannel channelDefault = new NotificationChannel(
                    CHANNEL_DEFAULT,
                    "Pagos de Prioridad Media",
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
            );
            channelDefault.setDescription("Notificaciones para servicios de importancia media");

            // Canal de baja prioridad
            NotificationChannel channelLow = new NotificationChannel(
                    CHANNEL_LOW,
                    "Pagos de Baja Prioridad",
                    android.app.NotificationManager.IMPORTANCE_LOW
            );
            channelLow.setDescription("Notificaciones para servicios de baja importancia");

            notificationManager.createNotificationChannel(channelHigh);
            notificationManager.createNotificationChannel(channelDefault);
            notificationManager.createNotificationChannel(channelLow);
        }
    }

    public void programarNotificacion(Servicio servicio) {
        // Calcular fecha de notificación (24 horas antes del vencimiento)
        Calendar notificationTime = Calendar.getInstance();
        notificationTime.setTime(servicio.getFechaVencimiento());
        notificationTime.add(Calendar.DAY_OF_MONTH, -1); // 24 horas antes

        // Solo programar si la fecha es futura
        if (notificationTime.getTimeInMillis() > System.currentTimeMillis()) {
            Intent intent = new Intent(context, NotificationReceiver.class);
            intent.putExtra("servicio_id", servicio.getId());
            intent.putExtra("servicio_nombre", servicio.getNombre());
            intent.putExtra("servicio_monto", servicio.getMonto());
            intent.putExtra("importancia", servicio.getImportancia());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    servicio.getNotificationId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        notificationTime.getTimeInMillis(),
                        pendingIntent
                );
            }
        }
    }

    public void cancelarNotificacion(int notificationId) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    public static void mostrarNotificacion(Context context, String nombre, double monto, String importancia) {
        android.app.NotificationManager notificationManager =
                (android.app.NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        String channelId;
        switch (importancia) {
            case "alta":
                channelId = CHANNEL_HIGH;
                break;
            case "baja":
                channelId = CHANNEL_LOW;
                break;
            default:
                channelId = CHANNEL_DEFAULT;
                break;
        }

        // Intent para abrir la app al tocar la notificación
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Recordatorio de Pago")
                .setContentText(nombre + " - " + String.format("S/. %.2f", monto))
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("El servicio " + nombre + " vence mañana. Monto: S/. " + String.format("%.2f", monto)))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
