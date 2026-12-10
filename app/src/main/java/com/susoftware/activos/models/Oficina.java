package com.susoftware.activos.models;

import androidx.annotation.NonNull;

public class Oficina {

    private int oidofi;
    private String oficina;
    private String sigla;
    private String direccion;
    private int idciu;

    public int getOidofi() {
        return oidofi;
    }

    public String getOficina() {
        return oficina;
    }

    public String getSigla() {
        return sigla;
    }

    public String getDireccion() {
        return direccion;
    }

    public int getIdciu() {
        return idciu;
    }

    @NonNull
    @Override
    public String toString() {
        if (oficina == null) {
            return "";
        }
        return oficina;
    }
}
