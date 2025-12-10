package ort.da.peajes.peajes.modelo.entidades;

public class Tarifa {
    private CategoriaVehiculo categoria;
    private int monto;

    public Tarifa(CategoriaVehiculo categoria, int monto){
        this.categoria = categoria; this.monto = monto;
    }
    public CategoriaVehiculo getCategoria(){ return categoria; }
    public int getMonto(){ return monto; }
}
