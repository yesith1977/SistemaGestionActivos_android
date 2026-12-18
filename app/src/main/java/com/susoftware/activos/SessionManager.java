package com.susoftware.activos;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Controla la expiración de la sesión por inactividad.
 * La sesión se guarda en las preferencias "MOV" (token, nombre, email).
 */
public final class SessionManager {

    /** Tiempo máximo sin interacción antes de cerrar la sesión. */
    public static final long TIEMPO_INACTIVIDAD_MS = 15 * 60 * 1000L; // 15 minutos

    private static final String PREFS = "MOV";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ULTIMA_ACTIVIDAD = "ultima_actividad";

    private SessionManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Guarda el momento actual como última actividad del usuario. */
    public static void registrarActividad(Context context) {
        prefs(context).edit()
                .putLong(KEY_ULTIMA_ACTIVIDAD, System.currentTimeMillis())
                .apply();
    }

    public static boolean haySesion(Context context) {
        String token = prefs(context).getString(KEY_TOKEN, "");
        return token != null && !token.trim().isEmpty();
    }

    /** Milisegundos que le quedan a la sesión; 0 o menos si ya expiró. */
    public static long tiempoRestante(Context context) {
        long ultima = prefs(context).getLong(KEY_ULTIMA_ACTIVIDAD, 0L);
        return ultima + TIEMPO_INACTIVIDAD_MS - System.currentTimeMillis();
    }

    /**
     * Borra los datos de la sesión. Conserva "Recordarme" (remember_email
     * y remembered_email) para que el correo siga apareciendo en el login.
     */
    public static void cerrarSesion(Context context) {
        prefs(context).edit()
                .remove(KEY_TOKEN)
                .remove("nombre")
                .remove("email")
                .remove(KEY_ULTIMA_ACTIVIDAD)
                .apply();
    }
}
