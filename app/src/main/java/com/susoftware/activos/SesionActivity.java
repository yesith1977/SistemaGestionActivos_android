package com.susoftware.activos;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Actividad base para las pantallas que requieren sesión iniciada.
 * Cierra la sesión y vuelve al login si el usuario no interactúa con la app
 * durante {@link SessionManager#TIEMPO_INACTIVIDAD_MS}, tanto si la app sigue
 * abierta como si vuelve desde segundo plano.
 */
public abstract class SesionActivity extends AppCompatActivity {

    /** Evita escribir en SharedPreferences en cada toque de pantalla. */
    private static final long INTERVALO_REGISTRO_MS = 10_000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable expirarSesion = this::verificarSesion;
    private long ultimoRegistro;

    @Override
    protected void onResume() {
        super.onResume();
        verificarSesion();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(expirarSesion);
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        long ahora = SystemClock.elapsedRealtime();
        if (ahora - ultimoRegistro >= INTERVALO_REGISTRO_MS) {
            ultimoRegistro = ahora;
            SessionManager.registrarActividad(this);
            programarExpiracion(SessionManager.TIEMPO_INACTIVIDAD_MS);
        }
    }

    private void verificarSesion() {
        if (!SessionManager.haySesion(this)) {
            irAlLogin(false);
            return;
        }
        long restante = SessionManager.tiempoRestante(this);
        if (restante <= 0) {
            irAlLogin(true);
        } else {
            programarExpiracion(restante);
        }
    }

    private void programarExpiracion(long delayMs) {
        handler.removeCallbacks(expirarSesion);
        handler.postDelayed(expirarSesion, delayMs);
    }

    private void irAlLogin(boolean porInactividad) {
        Log.d("MOV_LOGOUT", "Entrando a irAlLogin. Inactividad: " + porInactividad);

        handler.removeCallbacks(expirarSesion);

        // Obtener el token antes de eliminar la sesión local
        SharedPreferences preferencias =
                getSharedPreferences("MOV", MODE_PRIVATE);

        String token = preferencias.getString("token", "");
        Log.d("MOV_LOGOUT", "Token presente: " +
                (token != null && !token.trim().isEmpty()));

        // Solicitar a Laravel la revocación del token
        if (token != null && !token.trim().isEmpty()) {

            new Thread(() -> {

                HttpURLConnection conexion = null;

                try {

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

                    Log.d("MOV_LOGOUT", "Respuesta HTTP: " + respuesta);

                    if (respuesta != HttpURLConnection.HTTP_OK) {
                        // No se pudo confirmar la revocación remota.
                        // No mostrar ni registrar el token.
                    }

                } catch (Exception e) {
                    Log.e("MOV_LOGOUT", "Error de conexión: " + e.getClass().getSimpleName());
                    // Si falla la conexión, el cierre local continúa.
                    // El token podría seguir activo en Laravel.
                } finally {

                    if (conexion != null) {
                        conexion.disconnect();
                    }
                }

            }).start();
        }

        // Cerrar la sesión local inmediatamente
        SessionManager.cerrarSesion(this);

        // Mostrar el aviso si expiró por inactividad
        if (porInactividad) {

            Toast.makeText(
                    this,
                    R.string.session_expired,
                    Toast.LENGTH_LONG
            ).show();
        }

        // Regresar al inicio de sesión
        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
