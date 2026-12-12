package com.susoftware.activos.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.susoftware.activos.R;
import com.susoftware.activos.models.RegistroHistorial;

import java.util.ArrayList;
import java.util.List;

/** Muestra los registros del historial de movimientos de un activo. */
public class HistorialAdapter
        extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {

    private final List<RegistroHistorial> registros;

    public HistorialAdapter(List<RegistroHistorial> registros) {
        this.registros = registros == null ? new ArrayList<>() : registros;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historial, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RegistroHistorial registro = registros.get(position);
        Context context = holder.itemView.getContext();

        String movimiento = noVacio(registro.getMovimientoNombre())
                ? registro.getMovimientoNombre()
                : registro.getMovimiento();
        holder.txtMovimiento.setText(noVacio(movimiento)
                ? movimiento.trim()
                : context.getString(R.string.movement_name_unavailable));

        holder.txtFecha.setText(context.getString(
                R.string.asset_history_date,
                noVacio(registro.getFechaMovimiento())
                        ? registro.getFechaMovimiento().trim()
                        : context.getString(R.string.movement_date_unknown)
        ));

        String ciudad = registro.getCiudadNombre();
        String oficina = registro.getOficinaNombre();
        if (noVacio(ciudad) && noVacio(oficina)) {
            mostrar(holder.txtUbicacion, context.getString(
                    R.string.asset_history_location, ciudad.trim(), oficina.trim()));
        } else {
            mostrar(holder.txtUbicacion, noVacio(ciudad) ? ciudad.trim() : oficina);
        }

        mostrarFormato(holder.txtResponsable, R.string.asset_history_responsible,
                registro.getResponsable());
        mostrarFormato(holder.txtRecibe, R.string.asset_history_receiver,
                registro.getNombreRecibe());
        mostrarFormato(holder.txtGuia, R.string.asset_history_guide,
                registro.getGuia());
        mostrarFormato(holder.txtObservacion, R.string.asset_history_observation,
                registro.getObservacion());
        mostrarFormato(holder.txtRegistrado, R.string.asset_history_registered,
                registro.getFechaActual());
    }

    @Override
    public int getItemCount() {
        return registros.size();
    }

    private static void mostrarFormato(TextView view, int formato, String valor) {
        mostrar(view, noVacio(valor)
                ? view.getContext().getString(formato, valor.trim())
                : null);
    }

    private static void mostrar(TextView view, String texto) {
        if (noVacio(texto)) {
            view.setText(texto.trim());
            view.setVisibility(View.VISIBLE);
        } else {
            view.setVisibility(View.GONE);
        }
    }

    private static boolean noVacio(String valor) {
        return valor != null && !valor.trim().isEmpty() && !"null".equalsIgnoreCase(valor.trim());
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView txtMovimiento;
        final TextView txtFecha;
        final TextView txtUbicacion;
        final TextView txtResponsable;
        final TextView txtRecibe;
        final TextView txtGuia;
        final TextView txtObservacion;
        final TextView txtRegistrado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMovimiento = itemView.findViewById(R.id.txtHistMovimiento);
            txtFecha = itemView.findViewById(R.id.txtHistFecha);
            txtUbicacion = itemView.findViewById(R.id.txtHistUbicacion);
            txtResponsable = itemView.findViewById(R.id.txtHistResponsable);
            txtRecibe = itemView.findViewById(R.id.txtHistRecibe);
            txtGuia = itemView.findViewById(R.id.txtHistGuia);
            txtObservacion = itemView.findViewById(R.id.txtHistObservacion);
            txtRegistrado = itemView.findViewById(R.id.txtHistRegistrado);
        }
    }
}
