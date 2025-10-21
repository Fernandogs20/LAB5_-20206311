package com.example.lab5_20206311.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab5_20206311.R;
import com.example.lab5_20206311.model.HistorialPago;
import java.util.List;

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.HistorialViewHolder> {

    private List<HistorialPago> historial;
    private Context context;

    public HistorialAdapter(Context context, List<HistorialPago> historial) {
        this.context = context;
        this.historial = historial;
    }

    @NonNull
    @Override
    public HistorialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_historial, parent, false);
        return new HistorialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistorialViewHolder holder, int position) {
        HistorialPago pago = historial.get(position);

        holder.textNombreServicio.setText(pago.getNombreServicio());
        holder.textMontoPagado.setText(pago.getMontoFormateado());
        holder.textFechaPago.setText("Pagado el: " + pago.getFechaPagoFormateada());
        holder.textAnticipacion.setText(pago.getDescripcionAnticipacion());
    }

    @Override
    public int getItemCount() {
        return historial.size();
    }

    public void updateHistorial(List<HistorialPago> nuevoHistorial) {
        this.historial = nuevoHistorial;
        notifyDataSetChanged();
    }

    public static class HistorialViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView textNombreServicio, textMontoPagado, textFechaPago, textAnticipacion;

        public HistorialViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewHistorial);
            textNombreServicio = itemView.findViewById(R.id.textNombreServicio);
            textMontoPagado = itemView.findViewById(R.id.textMontoPagado);
            textFechaPago = itemView.findViewById(R.id.textFechaPago);
            textAnticipacion = itemView.findViewById(R.id.textAnticipacion);
        }
    }
}