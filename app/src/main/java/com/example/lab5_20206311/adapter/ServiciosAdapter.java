package com.example.lab5_20206311.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab5_20206311.R;
import com.example.lab5_20206311.model.Servicio;
import java.util.List;

public class ServiciosAdapter extends RecyclerView.Adapter<ServiciosAdapter.ServicioViewHolder> {

    public interface OnServicioClickListener {
        void onEditarClick(Servicio servicio);
        void onEliminarClick(Servicio servicio);
        void onMarcarPagadoClick(Servicio servicio);
    }

    private List<Servicio> servicios;
    private OnServicioClickListener listener;
    private Context context;

    public ServiciosAdapter(Context context, List<Servicio> servicios, OnServicioClickListener listener) {
        this.context = context;
        this.servicios = servicios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServicioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_servicio, parent, false);
        return new ServicioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServicioViewHolder holder, int position) {
        Servicio servicio = servicios.get(position);

        holder.textNombre.setText(servicio.getNombre());
        holder.textMonto.setText(servicio.getMontoFormateado());
        holder.textFecha.setText(servicio.getFechaVencimientoFormateada());
        holder.textImportancia.setText(servicio.getImportancia().toUpperCase());

        // Cambiar color según días hasta vencimiento
        int dias = servicio.diasHastaVencimiento();
        String diasTexto;
        if (dias < 0) {
            diasTexto = "Vencido (" + Math.abs(dias) + " días)";
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFCDD2")); // Rojo claro
        } else if (dias == 0) {
            diasTexto = "Vence hoy";
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFE0B2")); // Naranja claro
        } else if (dias <= 3) {
            diasTexto = "Faltan " + dias + " días";
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFF9C4")); // Amarillo claro
        } else {
            diasTexto = "Faltan " + dias + " días";
            holder.cardView.setCardBackgroundColor(Color.parseColor("#F1F8E9")); // Verde claro
        }
        holder.textDias.setText(diasTexto);

        // Cambiar color del texto de importancia
        switch (servicio.getImportancia()) {
            case "alta":
                holder.textImportancia.setTextColor(Color.parseColor("#D32F2F"));
                break;
            case "media":
                holder.textImportancia.setTextColor(Color.parseColor("#F57C00"));
                break;
            case "baja":
                holder.textImportancia.setTextColor(Color.parseColor("#388E3C"));
                break;
        }

        // Configurar botones
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditarClick(servicio);
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(servicio);
            }
        });

        holder.btnMarcarPagado.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMarcarPagadoClick(servicio);
            }
        });
    }

    @Override
    public int getItemCount() {
        return servicios.size();
    }

    public void updateServicios(List<Servicio> nuevosServicios) {
        this.servicios = nuevosServicios;
        notifyDataSetChanged();
    }

    public static class ServicioViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView textNombre, textMonto, textFecha, textImportancia, textDias;
        Button btnEditar, btnEliminar, btnMarcarPagado;

        public ServicioViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            textNombre = itemView.findViewById(R.id.textNombre);
            textMonto = itemView.findViewById(R.id.textMonto);
            textFecha = itemView.findViewById(R.id.textFecha);
            textImportancia = itemView.findViewById(R.id.textImportancia);
            textDias = itemView.findViewById(R.id.textDias);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnMarcarPagado = itemView.findViewById(R.id.btnMarcarPagado);
        }
    }
}