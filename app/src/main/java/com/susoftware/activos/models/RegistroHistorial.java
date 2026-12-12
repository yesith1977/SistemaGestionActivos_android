package com.susoftware.activos.models;

/**
 * Fila de la tabla registro devuelta por el endpoint historial/{id},
 * con los nombres de movimiento, ciudad y oficina resueltos por los joins.
 * Los campos son String para aceptar tanto números como texto desde el API.
 */
public class RegistroHistorial {

    private String oidreg;
    private String rpm;
    private String movimiento;
    private String movimiento_nombre;
    private String ciudad_nombre;
    private String oficina_nombre;
    private String fecha_movimiento;
    private String observacion;
    private String nombrere;
    private String guia;
    private String responsable;
    private String fecha_actual;

    public String getRpm() {
        return rpm;
    }

    public String getMovimiento() {
        return movimiento;
    }

    public String getMovimientoNombre() {
        return movimiento_nombre;
    }

    public String getCiudadNombre() {
        return ciudad_nombre;
    }

    public String getOficinaNombre() {
        return oficina_nombre;
    }

    public String getFechaMovimiento() {
        return fecha_movimiento;
    }

    public String getObservacion() {
        return observacion;
    }

    public String getNombreRecibe() {
        return nombrere;
    }

    public String getGuia() {
        return guia;
    }

    public String getOidreg() {
        return oidreg;
    }

    public String getResponsable() {
        return responsable;
    }

    /** Fecha en que se guardó el registro (columna fecha_actual). */
    public String getFechaActual() {
        return fecha_actual;
    }
}
