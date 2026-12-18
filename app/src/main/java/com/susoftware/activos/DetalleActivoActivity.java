package com.susoftware.activos;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.susoftware.activos.api.ApiClient;
import com.susoftware.activos.api.ApiService;
import com.susoftware.activos.adapters.HistorialAdapter;
import com.susoftware.activos.models.Activo;
import com.susoftware.activos.models.RegistroHistorial;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleActivoActivity extends SesionActivity {

    private TextView txtMarca;
    private TextView txtRpm;
    private TextView txtSerial;
    private TextView txtResponsable;
    private TextView txtEstado;
    private TextView txtHistorialEstado;
    private RecyclerView recyclerHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_activo);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.asset_detail_title);
        }

        txtMarca = findViewById(R.id.txtMarca);
        txtRpm = findViewById(R.id.txtRpm);
        txtSerial = findViewById(R.id.txtSerial);
        txtResponsable = findViewById(R.id.txtResponsable);
        txtEstado = findViewById(R.id.txtEstado);
        txtHistorialEstado = findViewById(R.id.txtHistorialEstado);
        recyclerHistorial = findViewById(R.id.recyclerHistorial);
        recyclerHistorial.setLayoutManager(new LinearLayoutManager(this));

        mostrarDatosIniciales();
        cargarDetalleActualizado();
        cargarHistorial();
    }

    private void cargarHistorial() {
        int activoId = getIntent().getIntExtra("idact", -1);
        String token = getSharedPreferences("MOV", MODE_PRIVATE)
                .getString("token", "");
        if (activoId < 0 || token.trim().isEmpty()) {
            mostrarEstadoHistorial(getString(R.string.asset_history_load_error));
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getHistorial("Bearer " + token.trim(), activoId)
                .enqueue(new Callback<List<RegistroHistorial>>() {

                    @Override
                    public void onResponse(
                            Call<List<RegistroHistorial>> call,
                            Response<List<RegistroHistorial>> response
                    ) {

                        // Token caducado, inválido o revocado
                        if (response.code() == 401) {

                            SessionManager.cerrarSesion(
                                    DetalleActivoActivity.this
                            );

                            Toast.makeText(
                                    DetalleActivoActivity.this,
                                    "Tu sesión ha caducado. Inicia sesión nuevamente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    DetalleActivoActivity.this,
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

                        // Mantener el control de errores existente
                        if (!response.isSuccessful()
                                || response.body() == null) {

                            mostrarEstadoHistorial(
                                    getString(R.string.asset_history_load_error)
                            );
                            return;
                        }

                        // Obtener el historial
                        List<RegistroHistorial> registros = response.body();

                        // Historial vacío
                        if (registros.isEmpty()) {

                            mostrarEstadoHistorial(
                                    getString(R.string.asset_history_empty)
                            );
                            return;
                        }

                        // Mostrar el historial normalmente
                        txtHistorialEstado.setVisibility(View.GONE);

                        recyclerHistorial.setVisibility(View.VISIBLE);

                        recyclerHistorial.setAdapter(
                                new HistorialAdapter(registros)
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<List<RegistroHistorial>> call,
                            Throwable error
                    ) {

                        mostrarEstadoHistorial(
                                getString(R.string.asset_history_load_error)
                        );
                    }
                });
    }

    private void mostrarEstadoHistorial(String mensaje) {
        recyclerHistorial.setVisibility(View.GONE);
        txtHistorialEstado.setVisibility(View.VISIBLE);
        txtHistorialEstado.setText(mensaje);
    }

    private void mostrarDatosIniciales() {
        txtMarca.setText(getString(
                R.string.asset_detail_brand,
                valorODesconocido(getIntent().getStringExtra("marca"))
        ));
        txtRpm.setText(getString(
                R.string.asset_detail_rpm,
                valorODesconocido(getIntent().getStringExtra("rpm"))
        ));
        txtSerial.setText(getString(
                R.string.asset_detail_serial,
                valorODesconocido(getIntent().getStringExtra("serial"))
        ));
        txtResponsable.setText(getString(
                R.string.asset_detail_responsible,
                valorODesconocido(getIntent().getStringExtra("responsable"))
        ));

        String estado = getIntent().getStringExtra("estado");
        actualizarEstado("1".equals(estado));
    }

    private void cargarDetalleActualizado() {
        int activoId = getIntent().getIntExtra("idact", -1);
        String token = getSharedPreferences("MOV", MODE_PRIVATE)
                .getString("token", "");
        if (activoId < 0 || token.trim().isEmpty()) {
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getActivo("Bearer " + token.trim(), activoId)
                .enqueue(new Callback<Activo>() {

                    @Override
                    public void onResponse(
                            Call<Activo> call,
                            Response<Activo> response
                    ) {

                        // Token caducado, inválido o revocado
                        if (response.code() == 401) {

                            SessionManager.cerrarSesion(
                                    DetalleActivoActivity.this
                            );

                            Toast.makeText(
                                    DetalleActivoActivity.this,
                                    "Tu sesión ha caducado. Inicia sesión nuevamente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    DetalleActivoActivity.this,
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
                        if (!response.isSuccessful()
                                || response.body() == null) {

                            Toast.makeText(
                                    DetalleActivoActivity.this,
                                    R.string.asset_detail_load_error,
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        // Mostrar los datos del activo
                        mostrarActivo(response.body());
                    }

                    @Override
                    public void onFailure(
                            Call<Activo> call,
                            Throwable error
                    ) {

                        Toast.makeText(
                                DetalleActivoActivity.this,
                                R.string.asset_detail_load_error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void mostrarActivo(Activo activo) {
        txtMarca.setText(getString(
                R.string.asset_detail_brand,
                valorODesconocido(activo.getMarca())
        ));
        txtRpm.setText(getString(
                R.string.asset_detail_rpm,
                valorODesconocido(activo.getRpm())
        ));
        txtSerial.setText(getString(
                R.string.asset_detail_serial,
                valorODesconocido(activo.getSerial_sn())
        ));

        String responsableNombre = activo.getResponsableNombre();
        String responsable = responsableNombre == null || responsableNombre.trim().isEmpty()
                ? activo.getResponsable()
                : responsableNombre;
        txtResponsable.setText(getString(
                R.string.asset_detail_responsible,
                valorODesconocido(responsable)
        ));
        actualizarEstado(activo.getEstado() == 1);
    }

    private void actualizarEstado(boolean activo) {
        txtEstado.setText(activo
                ? R.string.asset_status_active
                : R.string.asset_status_inactive);
        float density = getResources().getDisplayMetrics().density;
        txtEstado.setPadding(
                Math.round(10 * density),
                Math.round(4 * density),
                Math.round(10 * density),
                Math.round(4 * density)
        );
        int color = Color.parseColor(activo ? "#16834A" : "#C62828");
        txtEstado.setTextColor(Color.WHITE);
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(getResources().getDisplayMetrics().density * 6);
        txtEstado.setBackground(background);
    }

    private String valorODesconocido(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
