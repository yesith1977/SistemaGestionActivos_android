package com.susoftware.activos.models;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ActivoOrdering {

    private ActivoOrdering() {
    }

    public static List<Activo> newestFirst(List<Activo> activos) {
        List<Activo> ordered = new ArrayList<>(activos);
        ordered.sort(Comparator.comparingInt(Activo::getIdact).reversed());
        return ordered;
    }
}
