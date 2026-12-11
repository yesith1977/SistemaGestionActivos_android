package com.susoftware.activos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.susoftware.activos.adapters.ActivoAdapter;
import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.models.Activo;
import android.content.SharedPreferences;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActivosActivity extends AppCompatActivity {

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

        // OBTENER TOKEN GUARDADO
        SharedPreferences prefs =
                getSharedPreferences("MOV", MODE_PRIVATE);

        token = prefs.getString("token", "");

        // PRUEBA TEMPORAL
        Toast.makeText(
                this,
                "TOKEN: " + token,
                Toast.LENGTH_LONG
        ).show();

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

                        if (response.isSuccessful()
                                && response.body() != null) {

                            adapter =
                                    new ActivoAdapter(
                                            response.body()
                                    );

                            recyclerActivos.setAdapter(
                                    adapter
                            );

                        } else {

                            Toast.makeText(
                                    ActivosActivity.this,
                                    "No se encontraron activos",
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
                                "Error: " +
                                        t.getMessage(),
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

                        if (response.isSuccessful()
                                && response.body() != null) {

                            adapter =
                                    new ActivoAdapter(
                                            response.body()
                                    );

                            recyclerActivos.setAdapter(adapter);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Activo>> call,
                            Throwable t) {
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}