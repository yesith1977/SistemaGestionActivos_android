package com.susoftware.activos.models;

import com.google.gson.annotations.SerializedName;

public class Activo {

    @SerializedName(value = "idact", alternate = {"ID", "id", "Id"})
    private int idact;
    private String rpm;
    private String marca;
    private String serial_sn;
    private String responsable;
    private String responsable_nombre;
    private String ultimo_mov;
    private String fecha_ultimo_mov;
    private Integer ciudad_actual;
    private Integer oficina_actual;
    private int estado;

    public int getIdact() {
        return idact;
    }

    public String getRpm() {
        return rpm;
    }

    public String getMarca() {
        return marca;
    }

    public String getSerial_sn() {
        return serial_sn;
    }

    public String getResponsable() {
        return responsable;
    }

    public String getResponsableNombre() {
        return responsable_nombre;
    }

    public String getUltimo_mov() {
        return ultimo_mov;
    }

    public String getFecha_ultimo_mov() {
        return fecha_ultimo_mov;
    }

    public Integer getCiudad_actual() {
        return ciudad_actual;
    }

    public Integer getOficina_actual() {
        return oficina_actual;
    }

    public int getEstado() {
        return estado;
    }
}
