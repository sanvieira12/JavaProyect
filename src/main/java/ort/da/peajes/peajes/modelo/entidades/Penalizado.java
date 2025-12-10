package ort.da.peajes.peajes.modelo.entidades;

public class Penalizado extends EstadoPropietario {

    @Override
    public String nombre() { return "PENALIZADO"; }

    @Override
    public boolean puedeIngresar() { return true; }

    @Override
    public boolean puedeTransitar() { return true; }     

    @Override
    public boolean aplicaBonificaciones() { return false; }  

    @Override
    public boolean registraNotificaciones() { return false; } 
}
