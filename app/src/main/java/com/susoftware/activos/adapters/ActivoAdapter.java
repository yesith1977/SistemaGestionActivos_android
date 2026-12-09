package com.susoftware.activos.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.susoftware.activos.DetalleActivoActivity;
import com.susoftware.activos.models.Activo;

import java.util.List;

public class ActivoAdapter
        extends RecyclerView.Adapter<ActivoAdapter.ViewHolder> {

    private List<Activo> listaActivos;
    private List<Activo> listaCompleta;

    public ActivoAdapter(List<Activo> listaActivos) {
        this.listaActivos = listaActivos;
        this.listaCompleta = new ArrayList<>(listaActivos);
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        android.R.layout.simple_list_item_2,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Activo activo = listaActivos.get(position);

        holder.text1.setText(activo.getMarca());
        holder.text2.setText(activo.getRpm());

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    DetalleActivoActivity.class
            );

            intent.putExtra(
                    "marca",
                    activo.getMarca()
            );

            intent.putExtra(
                    "rpm",
                    activo.getRpm()
            );

            intent.putExtra(
                    "serial",
                    activo.getSerial_sn()
            );

            intent.putExtra(
                    "responsable",
                    activo.getResponsable()
            );

            intent.putExtra(
                    "estado",
                    String.valueOf(
                            activo.getEstado()
                    )
            );

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaActivos.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView text1;
        TextView text2;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            text1 =
                    itemView.findViewById(
                            android.R.id.text1
                    );

            text2 =
                    itemView.findViewById(
                            android.R.id.text2
                    );
        }
    }

    public void filtrar(String texto) {

        listaActivos.clear();

        if (texto.isEmpty()) {

            listaActivos.addAll(listaCompleta);

        } else {

            texto = texto.toLowerCase();

            for (Activo activo : listaCompleta) {

                if (
                        activo.getMarca()
                                .toLowerCase()
                                .contains(texto)

                                ||

                                activo.getRpm()
                                        .toLowerCase()
                                        .contains(texto)
                ) {

                    listaActivos.add(activo);
                }
            }
        }

        notifyDataSetChanged();
    }
}