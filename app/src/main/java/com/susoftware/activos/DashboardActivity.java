package com.susoftware.activos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    Button btnActivos;
    Button btnMovimiento;
    Button btnCerrarSesion;
    TextView txtUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        txtUsuario = findViewById(R.id.txtUsuario);
        btnActivos = findViewById(R.id.btnActivos);
        btnMovimiento = findViewById(R.id.btnMovimiento);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setTitle("Panel Principal");
        }

        String nombre =
                getSharedPreferences(
                        "MOV",
                        MODE_PRIVATE
                ).getString("nombre", "");

        txtUsuario.setText(
                "Bienvenido: " + nombre
        );

        btnActivos.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ActivosActivity.class
            );

            startActivity(intent);
        });

        btnMovimiento.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    MovimientoActivity.class
            ));
        });

        btnCerrarSesion.setOnClickListener(v -> {

            getSharedPreferences(
                    "MOV",
                    MODE_PRIVATE
            ).edit().clear().apply();

            Intent intent =
                    new Intent(
                            DashboardActivity.this,
                            MainActivity.class
                    );

            startActivity(intent);
            finish();
        });
    }

}