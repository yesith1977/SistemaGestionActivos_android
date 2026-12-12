package com.susoftware.activos.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.susoftware.activos.DetalleActivoActivity;
import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.ActivoOrdering;

import java.util.ArrayList;
import java.util.List;

public class ActivoAdapter
        extends RecyclerView.Adapter<ActivoAdapter.ViewHolder> {

    private List<Activo> listaActivos;
    private List<Activo> listaCompleta;

    public ActivoAdapter(List<Activo> listaActivos) {
        this.listaCompleta = ActivoOrdering.newestFirst(listaActivos);
        this.listaActivos = new ArrayList<>(listaCompleta);
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        com.susoftware.activos.R.layout.item_activo,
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

        holder.textMarca.setText(activo.getMarca() == null ? "" : activo.getMarca());
        holder.textCodigo.setText(
                holder.itemView.getContext().getString(
                        com.susoftware.activos.R.string.assets_code_format,
                        activo.getRpm() == null ? "" : activo.getRpm()
                )
        );

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    DetalleActivoActivity.class
            );

            intent.putExtra("idact", activo.getIdact());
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
                    activo.getResponsableNombre() == null
                            ? activo.getResponsable()
                            : activo.getResponsableNombre()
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

        TextView textMarca;
        TextView textCodigo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            textMarca = itemView.findViewById(
                    com.susoftware.activos.R.id.txtActivoMarca
            );
            textCodigo = itemView.findViewById(
                    com.susoftware.activos.R.id.txtActivoCodigo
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