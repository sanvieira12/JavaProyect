package ort.da.peajes.peajes.modelo.entidades;

public class Deshabilitado extends EstadoPropietario {

    @Override
    public String nombre() { return "DESHABILITADO"; }

    @Override
    public boolean puedeIngresar() { return false; } 

    @Override
    public boolean puedeTransitar() { return false; } 

    @Override
    public boolean aplicaBonificaciones() { return false; }

    @Override
    public boolean registraNotificaciones() { return true; }

    @Override public boolean puedeAsignarBonificacion() { return false; }

}

