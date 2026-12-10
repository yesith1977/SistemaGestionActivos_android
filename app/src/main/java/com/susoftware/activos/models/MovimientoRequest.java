package com.susoftware.activos.models;

public class MovimientoRequest {

    private final int activo_id;
    private final int tipo_movimiento;
    private final String fecha_movimiento;
    private final String observacion;
    private final Integer ciudad;
    private final Integer oficina;
    private final String nombrere;
    private final String guia;

    public MovimientoRequest(
            int activoId,
            int tipoMovimiento,
            String fechaMovimiento,
            String observacion,
            Integer ciudad,
            Integer oficina,
            String nombreRecibe,
            String guia
    ) {
        this.activo_id = activoId;
        this.tipo_movimiento = tipoMovimiento;
        this.fecha_movimiento = fechaMovimiento;
        this.observacion = observacion;
        this.ciudad = ciudad;
        this.oficina = oficina;
        this.nombrere = nombreRecibe;
        this.guia = guia;
    }
}
