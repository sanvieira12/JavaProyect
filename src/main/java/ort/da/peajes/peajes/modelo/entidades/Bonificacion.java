package ort.da.peajes.peajes.modelo.entidades;

public abstract class Bonificacion {
    public abstract String nombre();
    public int calcularDescuento(Transito t, Propietario p) { return 0; }
}
