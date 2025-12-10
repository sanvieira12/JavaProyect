package ort.da.peajes.peajes.modelo.entidades;

public class Suspendido extends EstadoPropietario {

    @Override
    public String nombre() { return "SUSPENDIDO"; }

    @Override
    public boolean puedeIngresar() { return true; }

    @Override
    public boolean puedeTransitar() { return false; } 

    @Override
    public boolean aplicaBonificaciones() { return false; }

    @Override
    public boolean registraNotificaciones() { return true; }
}