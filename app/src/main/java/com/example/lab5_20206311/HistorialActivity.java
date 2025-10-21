package com.example.lab5_20206311;


import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab5_20206311.adapter.HistorialAdapter;
import com.example.lab5_20206311.model.HistorialPago;
import com.example.lab5_20206311.storage.StorageManager;
import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistorial;
    private TextView textViewMensajeHistorial;
    private HistorialAdapter historialAdapter;

    private StorageManager storageManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        initializeViews();
        initializeManagers();
        setupRecyclerView();
        cargarHistorial();

        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Historial de Pagos");
        }
    }

    private void initializeViews() {
        recyclerViewHistorial = findViewById(R.id.recyclerViewHistorial);
        textViewMensajeHistorial = findViewById(R.id.textViewMensajeHistorial);
    }

    private void initializeManagers() {
        storageManager = new StorageManager(this);
    }

    private void setupRecyclerView() {
        recyclerViewHistorial.setLayoutManager(new LinearLayoutManager(this));
    }

    private void cargarHistorial() {
        List<HistorialPago> historial = storageManager.cargarHistorial();

        if (historial.isEmpty()) {
            mostrarMensajeVacio();
        } else {
            mostrarHistorial(historial);
        }
    }

    private void mostrarMensajeVacio() {
        recyclerViewHistorial.setVisibility(View.GONE);
        textViewMensajeHistorial.setVisibility(View.VISIBLE);
        textViewMensajeHistorial.setText("No hay pagos registrados en el historial");
    }

    private void mostrarHistorial(List<HistorialPago> historial) {
        recyclerViewHistorial.setVisibility(View.VISIBLE);
        textViewMensajeHistorial.setVisibility(View.GONE);

        if (historialAdapter == null) {
            historialAdapter = new HistorialAdapter(this, historial);
            recyclerViewHistorial.setAdapter(historialAdapter);
        } else {
            historialAdapter.updateHistorial(historial);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}