package ort.da.peajes.peajes.modelo.entidades;

import java.time.DayOfWeek;

public class Trabajadores extends Bonificacion {
    @Override public String nombre() { return "Trabajadores"; }
    @Override public int calcularDescuento(Transito t, Propietario p) {
        if (t == null || p == null || t.getFechaHora() == null) return 0;
        DayOfWeek d = t.getFechaHora().getDayOfWeek();
        boolean habil = d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY;
        return habil ? Math.round(t.getMontoBase() * 0.8f) : 0; // 80% de descuento
    }
}

