package com.susoftware.activos.models;

import java.util.List;

public class TipoMovimiento {

    private int idmov;
    private String movimiento;

    public int getIdmov() {
        return idmov;
    }

    public String getMovimiento() {
        return movimiento;
    }

    public static String resolverNombre(String valor, List<TipoMovimiento> catalogo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        final int id;
        try {
            id = Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return valor;
        }
        if (catalogo == null) {
            return null;
        }
        for (TipoMovimiento tipo : catalogo) {
            if (tipo.getIdmov() == id) {
                return tipo.getMovimiento();
            }
        }
        return null;
    }

    public static boolean esMismoTipo(
            String movimientoActual,
            TipoMovimiento movimientoSeleccionado,
            List<TipoMovimiento> catalogo
    ) {
        if (movimientoSeleccionado == null || movimientoActual == null
                || movimientoActual.trim().isEmpty()
                || movimientoSeleccionado.getMovimiento() == null) {
            return false;
        }
        String nombreActual = resolverNombre(movimientoActual, catalogo);
        String nombreSeleccionado = movimientoSeleccionado.getMovimiento();
        return nombreActual != null
                && nombreActual.trim().equalsIgnoreCase(nombreSeleccionado.trim());
    }

    @Override
    public String toString() {
        return movimiento == null ? "" : movimiento;
    }
}
