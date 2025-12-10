package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDate;

public class Frecuentes extends Bonificacion {
    @Override public String nombre() { return "Frecuentes"; }
    @Override public int calcularDescuento(Transito t, Propietario p) {
        if (t == null || p == null || t.getVehiculo() == null || t.getPuesto() == null) return 0;
        LocalDate hoy = t.getFechaHora() != null ? t.getFechaHora().toLocalDate() : LocalDate.now();
        long previosMismoDiaMismoPuestoYMismoVehiculo = t.getVehiculo().getHistorial().stream()
                .filter(x -> x != null && x.getFechaHora() != null && x.getPuesto() != null)
                .filter(x -> x.getFechaHora().toLocalDate().equals(hoy))
                .filter(x -> x.getPuesto().getNombre().equalsIgnoreCase(t.getPuesto().getNombre()))
                .count();
        return previosMismoDiaMismoPuestoYMismoVehiculo >= 1 ? Math.round(t.getMontoBase() * 0.5f) : 0;
    }
}

