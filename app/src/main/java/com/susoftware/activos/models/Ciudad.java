package com.susoftware.activos.models;

import androidx.annotation.NonNull;

public class Ciudad {

    private int idciu;
    private String sigla;
    private String nombrec;

    public int getIdciu() {
        return idciu;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNombrec() {
        return nombrec;
    }

    @NonNull
    @Override
    public String toString() {
        if (nombrec == null) {
            return "";
        }
        return sigla == null || sigla.trim().isEmpty()
                ? nombrec
                : sigla + " - " + nombrec;
    }
}
