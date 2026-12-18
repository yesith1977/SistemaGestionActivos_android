package com.susoftware.activos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.URL;

public class DashboardActivity extends SesionActivity {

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

            btnCerrarSesion.setEnabled(false);

            SharedPreferences prefs = getSharedPreferences(
                    "MOV",
                    MODE_PRIVATE
            );

            String token = prefs.getString("token", "");

            new Thread(() -> {

                boolean revocado = false;
                HttpURLConnection conexion = null;

                try {

                    if (token != null && !token.isEmpty()) {

                        URL url = new URL(
                                "https://activos.susoftware.net/api/logout"
                        );

                        conexion = (HttpURLConnection) url.openConnection();

                        conexion.setRequestMethod("POST");
                        conexion.setRequestProperty(
                                "Authorization",
                                "Bearer " + token
                        );
                        conexion.setRequestProperty(
                                "Accept",
                                "application/json"
                        );

                        conexion.setConnectTimeout(10000);
                        conexion.setReadTimeout(10000);

                        int respuesta = conexion.getResponseCode();

                        revocado = (respuesta == 200);
                    }

                } catch (Exception e) {
                    // No registrar el token ni otras credenciales.
                } finally {

                    if (conexion != null) {
                        conexion.disconnect();
                    }
                }

                boolean resultado = revocado;

                runOnUiThread(() -> {

                    SessionManager.cerrarSesion(
                            DashboardActivity.this
                    );

                    if (!resultado) {
                        Toast.makeText(
                                DashboardActivity.this,
                                "Sesión cerrada en el dispositivo. No se pudo confirmar el cierre en el servidor.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    Intent intent = new Intent(
                            DashboardActivity.this,
                            MainActivity.class
                    );

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();

                });

            }).start();

        });
    }

}