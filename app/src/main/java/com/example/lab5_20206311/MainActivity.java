package com.example.lab5_20206311;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5_20206311.adapter.ServiciosAdapter;
import com.example.lab5_20206311.model.Servicio;
import com.example.lab5_20206311.model.HistorialPago;
import com.example.lab5_20206311.notifications.NotificationManager;
import com.example.lab5_20206311.storage.StorageManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ServiciosAdapter.OnServicioClickListener {

    private RecyclerView recyclerViewServicios;
    private ServiciosAdapter serviciosAdapter;
    private TextView textViewMensaje;
    private FloatingActionButton fabAgregar;

    private StorageManager storageManager;
    private NotificationManager notificationManager;
    private List<Servicio> servicios;

    private static final int REQUEST_CODE_AGREGAR = 1;
    private static final int REQUEST_CODE_EDITAR = 2;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeManagers();
        setupRecyclerView();
        cargarServicios();
        pedirPermisoNotificaciones(); // ✅ Solicita permiso para notificaciones en Android 13+
    }

    private void initializeViews() {
        recyclerViewServicios = findViewById(R.id.recyclerViewServicios);
        textViewMensaje = findViewById(R.id.textViewMensaje);
        fabAgregar = findViewById(R.id.fabAgregar);

        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioServicioActivity.class);
            startActivityForResult(intent, REQUEST_CODE_AGREGAR);
        });
    }

    private void initializeManagers() {
        storageManager = new StorageManager(this);
        notificationManager = new NotificationManager(this);
    }

    private void setupRecyclerView() {
        recyclerViewServicios.setLayoutManager(new LinearLayoutManager(this));
    }

    private void cargarServicios() {
        servicios = storageManager.cargarServicios();

        if (servicios.isEmpty()) {
            mostrarMensajeVacio();
        } else {
            mostrarServicios();
        }
    }

    private void mostrarMensajeVacio() {
        recyclerViewServicios.setVisibility(View.GONE);
        textViewMensaje.setVisibility(View.VISIBLE);
        textViewMensaje.setText("No hay servicios registrados");
    }

    private void mostrarServicios() {
        recyclerViewServicios.setVisibility(View.VISIBLE);
        textViewMensaje.setVisibility(View.GONE);

        if (serviciosAdapter == null) {
            serviciosAdapter = new ServiciosAdapter(this, servicios, this);
            recyclerViewServicios.setAdapter(serviciosAdapter);
        } else {
            serviciosAdapter.updateServicios(servicios);
        }
    }

    @Override
    public void onEditarClick(Servicio servicio) {
        Intent intent = new Intent(MainActivity.this, FormularioServicioActivity.class);
        intent.putExtra("servicio", servicio);
        startActivityForResult(intent, REQUEST_CODE_EDITAR);
    }

    @Override
    public void onEliminarClick(Servicio servicio) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Servicio")
                .setMessage("¿Estás seguro de que deseas eliminar el servicio " + servicio.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    // Cancelar notificación programada
                    notificationManager.cancelarNotificacion(servicio.getNotificationId());

                    // Eliminar del almacenamiento
                    storageManager.eliminarServicio(servicio.getId());

                    // Actualizar lista
                    cargarServicios();

                    Toast.makeText(this, "Servicio eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onMarcarPagadoClick(Servicio servicio) {
        new AlertDialog.Builder(this)
                .setTitle("Marcar como Pagado")
                .setMessage("¿Confirmas el pago del servicio " + servicio.getNombre() + "?")
                .setPositiveButton("Confirmar", (dialog, which) -> {
                    marcarServicioPagado(servicio);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void marcarServicioPagado(Servicio servicio) {
        // Calcular días de anticipación
        int diasAnticipacion = servicio.diasHastaVencimiento();

        // Crear registro en historial
        HistorialPago historialPago = new HistorialPago(
                servicio.getNombre(),
                servicio.getMonto(),
                servicio.getFechaVencimiento(),
                diasAnticipacion
        );

        storageManager.agregarHistorialPago(historialPago);

        // Cancelar notificación actual
        notificationManager.cancelarNotificacion(servicio.getNotificationId());

        // Si es servicio recurrente, crear nuevo servicio para la próxima fecha
        if (!servicio.getPeriodicidad().equals("una_vez")) {
            Date proximaFecha = servicio.calcularProximaFecha();
            if (proximaFecha != null) {
                Servicio nuevoServicio = new Servicio(
                        servicio.getNombre(),
                        servicio.getMonto(),
                        proximaFecha,
                        servicio.getPeriodicidad(),
                        servicio.getImportancia()
                );

                storageManager.agregarServicio(nuevoServicio);
                notificationManager.programarNotificacion(nuevoServicio);
            }
        }

        // Eliminar servicio actual
        storageManager.eliminarServicio(servicio.getId());

        // Actualizar lista
        cargarServicios();

        Toast.makeText(this, "Pago registrado correctamente", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            cargarServicios(); // Recargar la lista cuando se agregue o edite un servicio
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_historial) {
            Intent intent = new Intent(this, HistorialActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // -------------------------------------------------------------
    // 🔔 PERMISO DE NOTIFICACIONES PARA ANDROID 13+
    // -------------------------------------------------------------
    private void pedirPermisoNotificaciones() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION
                );
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso de notificaciones concedido", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No se concedió permiso para notificaciones", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
