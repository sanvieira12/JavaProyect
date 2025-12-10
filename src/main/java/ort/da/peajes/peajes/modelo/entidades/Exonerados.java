package ort.da.peajes.peajes.modelo.entidades;

public class Exonerados extends Bonificacion {
    @Override public String nombre() { return "Exonerados"; }
    @Override public int calcularDescuento(Transito t, Propietario p) {
        if (t == null || p == null) return 0;
        return Math.max(0, t.getMontoBase()); 
    }
}

