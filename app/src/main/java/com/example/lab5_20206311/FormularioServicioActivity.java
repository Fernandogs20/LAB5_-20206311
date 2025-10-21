package com.example.lab5_20206311;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.lab5_20206311.model.Servicio;
import com.example.lab5_20206311.notifications.NotificationManager;
import com.example.lab5_20206311.storage.StorageManager;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FormularioServicioActivity extends AppCompatActivity {

    private EditText editTextNombre;
    private EditText editTextMonto;
    private TextView textViewFecha;
    private Spinner spinnerPeriodicidad;
    private Spinner spinnerImportancia;
    private Button buttonFecha;
    private Button buttonGuardar;
    private Button buttonCancelar;

    private StorageManager storageManager;
    private NotificationManager notificationManager;
    private Servicio servicioExistente;
    private Date fechaSeleccionada;
    private boolean esEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_servicio);

        initializeViews();
        initializeManagers();
        setupSpinners();
        setupDatePicker();
        checkForExistingServicio();
        setupButtons();
    }

    private void initializeViews() {
        editTextNombre = findViewById(R.id.editTextNombre);
        editTextMonto = findViewById(R.id.editTextMonto);
        textViewFecha = findViewById(R.id.textViewFecha);
        spinnerPeriodicidad = findViewById(R.id.spinnerPeriodicidad);
        spinnerImportancia = findViewById(R.id.spinnerImportancia);
        buttonFecha = findViewById(R.id.buttonFecha);
        buttonGuardar = findViewById(R.id.buttonGuardar);
        buttonCancelar = findViewById(R.id.buttonCancelar);
    }

    private void initializeManagers() {
        storageManager = new StorageManager(this);
        notificationManager = new NotificationManager(this);
    }

    private void setupSpinners() {
        // Spinner de periodicidad
        String[] periodicidades = {"una_vez", "mensual", "bimestral", "trimestral", "anual"};
        String[] periodicidadesDisplay = {"Una vez", "Mensual", "Bimestral", "Trimestral", "Anual"};
        ArrayAdapter<String> adapterPeriodicidad = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, periodicidadesDisplay);
        adapterPeriodicidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriodicidad.setAdapter(adapterPeriodicidad);

        // Spinner de importancia
        String[] importancias = {"alta", "media", "baja"};
        String[] importanciasDisplay = {"Alta", "Media", "Baja"};
        ArrayAdapter<String> adapterImportancia = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, importanciasDisplay);
        adapterImportancia.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerImportancia.setAdapter(adapterImportancia);
    }

    private void setupDatePicker() {
        buttonFecha.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            if (fechaSeleccionada != null) {
                calendar.setTime(fechaSeleccionada);
            }

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(year, month, dayOfMonth);
                        fechaSeleccionada = selectedCalendar.getTime();
                        updateFechaDisplay();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            // No permitir fechas pasadas
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void updateFechaDisplay() {
        if (fechaSeleccionada != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            textViewFecha.setText(sdf.format(fechaSeleccionada));
        }
    }

    private void checkForExistingServicio() {
        servicioExistente = (Servicio) getIntent().getSerializableExtra("servicio");
        if (servicioExistente != null) {
            esEdicion = true;
            setTitle("Editar Servicio");
            fillFormWithExistingData();
        } else {
            setTitle("Agregar Servicio");
        }
    }

    private void fillFormWithExistingData() {
        editTextNombre.setText(servicioExistente.getNombre());
        editTextMonto.setText(String.valueOf(servicioExistente.getMonto()));
        fechaSeleccionada = servicioExistente.getFechaVencimiento();
        updateFechaDisplay();

        // Seleccionar periodicidad
        String[] periodicidades = {"una_vez", "mensual", "bimestral", "trimestral", "anual"};
        for (int i = 0; i < periodicidades.length; i++) {
            if (periodicidades[i].equals(servicioExistente.getPeriodicidad())) {
                spinnerPeriodicidad.setSelection(i);
                break;
            }
        }

        // Seleccionar importancia
        String[] importancias = {"alta", "media", "baja"};
        for (int i = 0; i < importancias.length; i++) {
            if (importancias[i].equals(servicioExistente.getImportancia())) {
                spinnerImportancia.setSelection(i);
                break;
            }
        }
    }

    private void setupButtons() {
        buttonGuardar.setOnClickListener(v -> guardarServicio());
        buttonCancelar.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void guardarServicio() {
        if (!validarFormulario()) {
            return;
        }

        String nombre = editTextNombre.getText().toString().trim();
        double monto = Double.parseDouble(editTextMonto.getText().toString());

        String[] periodicidades = {"una_vez", "mensual", "bimestral", "trimestral", "anual"};
        String periodicidad = periodicidades[spinnerPeriodicidad.getSelectedItemPosition()];

        String[] importancias = {"alta", "media", "baja"};
        String importancia = importancias[spinnerImportancia.getSelectedItemPosition()];

        if (esEdicion) {
            // Cancelar notificación anterior
            notificationManager.cancelarNotificacion(servicioExistente.getNotificationId());

            // Actualizar servicio existente
            servicioExistente.setNombre(nombre);
            servicioExistente.setMonto(monto);
            servicioExistente.setFechaVencimiento(fechaSeleccionada);
            servicioExistente.setPeriodicidad(periodicidad);
            servicioExistente.setImportancia(importancia);

            storageManager.actualizarServicio(servicioExistente);
            notificationManager.programarNotificacion(servicioExistente);

            Toast.makeText(this, "Servicio actualizado correctamente", Toast.LENGTH_SHORT).show();
        } else {
            // Crear nuevo servicio
            Servicio nuevoServicio = new Servicio(nombre, monto, fechaSeleccionada, periodicidad, importancia);
            storageManager.agregarServicio(nuevoServicio);
            notificationManager.programarNotificacion(nuevoServicio);

            Toast.makeText(this, "Servicio agregado correctamente", Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }

    private boolean validarFormulario() {
        String nombre = editTextNombre.getText().toString().trim();
        String montoStr = editTextMonto.getText().toString().trim();

        if (nombre.isEmpty()) {
            editTextNombre.setError("El nombre del servicio es obligatorio");
            editTextNombre.requestFocus();
            return false;
        }

        if (montoStr.isEmpty()) {
            editTextMonto.setError("El monto es obligatorio");
            editTextMonto.requestFocus();
            return false;
        }

        try {
            double monto = Double.parseDouble(montoStr);
            if (monto <= 0) {
                editTextMonto.setError("El monto debe ser mayor a 0");
                editTextMonto.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            editTextMonto.setError("Ingrese un monto válido");
            editTextMonto.requestFocus();
            return false;
        }

        if (fechaSeleccionada == null) {
            Toast.makeText(this, "Debe seleccionar una fecha de vencimiento", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}