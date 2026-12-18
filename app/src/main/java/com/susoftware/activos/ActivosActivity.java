package com.susoftware.activos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import com.susoftware.activos.adapters.ActivoAdapter;
import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.models.Activo;
import android.content.SharedPreferences;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActivosActivity extends SesionActivity {

    private RecyclerView recyclerActivos;
    private EditText txtBuscar;
    private ActivoAdapter adapter;

    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_activos);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Activos");
        }

        txtBuscar = findViewById(R.id.txtBuscar);

        recyclerActivos =
                findViewById(R.id.recyclerActivos);

        recyclerActivos.setLayoutManager(
                new LinearLayoutManager(this)
        );

        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        token = prefs.getString("token", "");

        cargarActivos();

        txtBuscar.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        String texto = s.toString().trim();

                        if (texto.isEmpty()) {
                            cargarActivos();
                        } else {
                            buscarActivos(texto);
                        }
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                });
    }

    private void cargarActivos() {

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        apiService.getActivos(
                "Bearer " + token
        ).enqueue(
                new Callback<List<Activo>>() {

                    @Override
                    public void onResponse(
                            Call<List<Activo>> call,
                            Response<List<Activo>> response) {

                        // Token inválido, vencido o revocado
                        if (response.code() == 401) {

                            SessionManager.cerrarSesion(ActivosActivity.this);

                            Toast.makeText(
                                    ActivosActivity.this,
                                    "Tu sesión ha caducado. Inicia sesión nuevamente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    ActivosActivity.this,
                                    MainActivity.class
                            );

                            intent.addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);
                            finish();
                            return;
                        }

                        // Respuesta correcta
                        if (response.isSuccessful()
                                && response.body() != null) {

                            adapter = new ActivoAdapter(
                                    response.body()
                            );

                            recyclerActivos.setAdapter(adapter);

                        } else {

                            Toast.makeText(
                                    ActivosActivity.this,
                                    "No se pudo consultar la lista de activos",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Activo>> call,
                            Throwable t) {

                        Toast.makeText(
                                ActivosActivity.this,
                                "No se pudo conectar con el servidor",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void buscarActivos(String texto) {

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        apiService.buscarActivos(        "Bearer " + token,
                texto).enqueue(
                new Callback<List<Activo>>() {


                    @Override
                    public void onResponse(
                            Call<List<Activo>> call,
                            Response<List<Activo>> response) {

                        // Token caducado, inválido o revocado
                        if (response.code() == 401) {

                            SessionManager.cerrarSesion(ActivosActivity.this);

                            Toast.makeText(
                                    ActivosActivity.this,
                                    "Tu sesión ha caducado. Inicia sesión nuevamente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    ActivosActivity.this,
                                    MainActivity.class
                            );

                            intent.addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);
                            finish();
                            return;
                        }

                        // Mantener el comportamiento original
                        if (response.isSuccessful()
                                && response.body() != null) {

                            adapter = new ActivoAdapter(
                                    response.body()
                            );

                            recyclerActivos.setAdapter(adapter);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Activo>> call,
                            Throwable t) {

                        // Mantener el comportamiento original:
                        // no mostrar mensajes adicionales.
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}